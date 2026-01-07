package com.example.guandan_review.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.guandan_review.dto.*;
import com.example.guandan_review.dto.postDTO.*;
import com.example.guandan_review.entity.*;
import com.example.guandan_review.enums.OperationResult;
import com.example.guandan_review.enums.UserRole;
import com.example.guandan_review.mapper.*;
import com.example.guandan_review.service.OperationLogService;
import com.example.guandan_review.service.PostService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PostAttachmentMapper postAttachmentMapper;

    @Autowired
    private PostTagMapper postTagMapper;

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private GameRecordMapper gameRecordMapper;

    @Autowired
    private ConversationMapper conversationMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Post> createPost(PostCreateReq req) {
        try {
            if (req.getGameRecordId() != null) {
                GameRecord gameRecord = gameRecordMapper.selectById(req.getGameRecordId());
                if (gameRecord == null) {
                    return CommonResp.fail("关联的对局记录不存在");
                }
            }

            if (req.getConversationId() != null) {
                Conversation conversation = conversationMapper.selectById(req.getConversationId());
                if (conversation == null) {
                    return CommonResp.fail("关联的对话不存在");
                }
            }

            Post post = new Post();
            BeanUtils.copyProperties(req, post);
            post.setCreateTime(LocalDateTime.now());
            post.setUpdateTime(LocalDateTime.now());
            post.setViewCount(0);
            post.setLikeCount(0);
            post.setCommentCount(0);
            post.setIsTop(0);
            post.setIsEssence(0);
            post.setStatus("NORMAL");
            post.setIsDeleted(0);

            postMapper.insert(post);

            if (req.getAttachmentUrls() != null && !req.getAttachmentUrls().isEmpty()) {
                for (String attachmentUrl : req.getAttachmentUrls()) {
                    PostAttachment attachment = new PostAttachment();
                    attachment.setPostId(post.getId());
                    attachment.setFileUrl(attachmentUrl);
                    attachment.setFileName(attachmentUrl.substring(attachmentUrl.lastIndexOf("/") + 1));
                    attachment.setAttachmentType(determineAttachmentType(attachmentUrl));
                    attachment.setCreateTime(LocalDateTime.now());
                    attachment.setIsDeleted(0);
                    postAttachmentMapper.insert(attachment);
                }
            }

            if (req.getTags() != null && !req.getTags().isEmpty()) {
                for (String tagName : req.getTags()) {
                    Tag tag = tagMapper.selectByTagName(tagName);
                    if (tag == null) {
                        tag = new Tag();
                        tag.setTagName(tagName);
                        tag.setCreateTime(LocalDateTime.now());
                        tag.setIsDeleted(0);
                        tagMapper.insert(tag);
                    }

                    PostTag postTag = new PostTag();
                    postTag.setPostId(post.getId());
                    postTag.setTagId(tag.getId());
                    postTag.setCreateTime(LocalDateTime.now());
                    postTagMapper.insert(postTag);
                    updateTagPostCount(tag.getId());
                }
            }
            operationLogService.recordOperationLog(req.getUserId(), null,
                    "POST", "创建帖子"+req.getTitle(),"未知", OperationResult.SUCCESS);
            return CommonResp.success(post);
        } catch (Exception e) {
            operationLogService.recordOperationLog(req.getUserId(), null,
                    "POST", "创建帖子"+req.getTitle(),"未知", OperationResult.FAIL);
            return CommonResp.fail("创建帖子失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Post> updatePost(PostUpdateReq req) {
        try {
            Post existingPost = postMapper.selectById(req.getId());
            if (existingPost == null) {
                return CommonResp.fail("帖子不存在");
            }

            List<Tag> oldTags = tagMapper.selectByPostId(existingPost.getId());

            existingPost.setTitle(req.getTitle());
            existingPost.setContent(req.getContent());
            existingPost.setUpdateTime(LocalDateTime.now());

            postMapper.updateById(existingPost);

            if (req.getAttachmentUrls() != null) {
                postAttachmentMapper.deleteByPostId(existingPost.getId());

                for (String attachmentUrl : req.getAttachmentUrls()) {
                    PostAttachment attachment = new PostAttachment();
                    attachment.setPostId(existingPost.getId());
                    attachment.setFileUrl(attachmentUrl);
                    attachment.setFileName(attachmentUrl.substring(attachmentUrl.lastIndexOf("/") + 1));
                    attachment.setAttachmentType(determineAttachmentType(attachmentUrl));
                    attachment.setCreateTime(LocalDateTime.now());
                    attachment.setIsDeleted(0);
                    postAttachmentMapper.insert(attachment);
                }
            }

            if (req.getTags() != null) {
                postTagMapper.deleteByPostId(existingPost.getId());

                for (String tagName : req.getTags()) {
                    Tag tag = tagMapper.selectByTagName(tagName);
                    if (tag == null) {
                        tag = new Tag();
                        tag.setTagName(tagName);
                        tag.setCreateTime(LocalDateTime.now());
                        tag.setIsDeleted(0);
                        tagMapper.insert(tag);
                    }

                    PostTag postTag = new PostTag();
                    postTag.setPostId(existingPost.getId());
                    postTag.setTagId(tag.getId());
                    postTag.setCreateTime(LocalDateTime.now());
                    postTagMapper.insert(postTag);
                }
                for (Tag tag : oldTags) {
                    updateTagPostCount(tag.getId());
                }
                for (String tagName : req.getTags()) {
                    Tag tag = tagMapper.selectByTagName(tagName);
                    if (tag != null) {
                        updateTagPostCount(tag.getId());
                    }
                }
            }

            return CommonResp.success(existingPost);
        } catch (Exception e) {
            return CommonResp.fail("更新帖子失败：" + e.getMessage());
        }
    }

    @Override
    public CommonResp<Integer> getPostCount(Long userId){
        if (userId == null) {
            return CommonResp.fail("用户ID不能为空");
        }
        return CommonResp.success(postMapper.countByUserId(userId));
    }

    @Override
    public CommonResp<Integer> getPostLikeCount(Long userId) {
        if (userId == null) {
            return CommonResp.fail("用户ID不能为空");
        }
        try {
            int totalLikeCount = postMapper.getTotalLikeCountByUserId(userId);
            return CommonResp.success(totalLikeCount);
        } catch (Exception e) {
            return CommonResp.fail("获取用户总获赞量失败：" + e.getMessage());
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Void> deletePost(Long postId, Long userId) {
        try {
            Post post = postMapper.selectById(postId);
            if (post == null) {
                return CommonResp.fail("帖子不存在");
            }

            if (!post.getUserId().equals(userId) || userMapper.selectById(userId).getRole().equals(UserRole.ADMIN)) {
                return CommonResp.fail("没有权限删除此帖子");
            }

            List<Tag> tags = tagMapper.selectByPostId(postId);

            postMapper.deleteById(postId);

            postAttachmentMapper.deleteByPostId(postId);
            postTagMapper.deleteByPostId(postId);

            LambdaQueryWrapper<Comment> commentWrapper = new LambdaQueryWrapper<>();
            commentWrapper.eq(Comment::getPostId, postId);
            List<Comment> comments = commentMapper.selectList(commentWrapper);
            for (Comment comment : comments) {
                comment.setIsDeleted(1);
                commentMapper.updateById(comment);
            }

            for (Tag tag : tags) {
                updateTagPostCount(tag.getId());
            }
            operationLogService.recordOperationLog(userId, null,
                    "POST", "删除帖子"+post.getTitle(),"未知", OperationResult.SUCCESS);
            return CommonResp.success();
        } catch (Exception e) {
            operationLogService.recordOperationLog(userId, null,
                    "POST", "删除帖子"+postId,"未知", OperationResult.FAIL);
            return CommonResp.fail("删除帖子失败：" + e.getMessage());
        }
    }

    @Override
    public CommonResp<PostDetailDTO> getPostDetail(Long postId) {
        try {
            PostListDTO postListDTO = postMapper.selectPostDetail(postId);
            if (postListDTO == null) {
                return CommonResp.fail("帖子不存在");
            }

            incrementViewCount(postId);

            PostDetailDTO detailDTO = new PostDetailDTO();
            BeanUtils.copyProperties(postListDTO, detailDTO);

            List<PostAttachment> attachments = postAttachmentMapper.selectByPostId(postId);
            detailDTO.setAttachments(attachments);

            List<Tag> tags = tagMapper.selectByPostId(postId);
            List<String> tagNames = tags.stream()
                    .map(Tag::getTagName)
                    .collect(Collectors.toList());
            detailDTO.setTags(tagNames);

            return CommonResp.success(detailDTO);
        } catch (Exception e) {
            return CommonResp.fail("获取帖子详情失败：" + e.getMessage());
        }
    }

    @Override
    public CommonResp<PageResultDTO<PostListDTO>> getPostList(PostListQueryDTO query) {
        try {
            Page<PostListDTO> page = new Page<>(query.getCurrent(), query.getSize());
            List<PostListDTO> records = postMapper.selectPostList(
                    query.getKeyword(),
                    query.getPostType(),
                    query.getUserId(),
                    query.getTagNames(),
                    query.getTagNames() != null ? query.getTagNames().size() : 0,
                    query.getFuzzyTagSearch()
            );

            long total = records.size();
            PageResultDTO<PostListDTO> pageResult = new PageResultDTO<>();
            int pages = (int) Math.ceil((double) total / query.getSize());

            int start = (query.getCurrent() - 1) * query.getSize();
            int end = Math.min(start + query.getSize(), records.size());
            List<PostListDTO> pagedRecords = records.subList(start, end);

            pageResult.setRecords(pagedRecords);
            pageResult.setTotal(total);
            pageResult.setCurrent(query.getCurrent());
            pageResult.setSize(query.getSize());
            pageResult.setPages(pages);

            return CommonResp.success(pageResult);
        } catch (Exception e) {
            return CommonResp.fail("获取帖子列表失败：" + e.getMessage());
        }
    }

    @Override
    public CommonResp<List<PostListDTO>> getHotPosts(int limit) {
        try {
            List<PostListDTO> hotPosts = postMapper.selectHotPosts(limit);
            return CommonResp.success(hotPosts);
        } catch (Exception e) {
            return CommonResp.fail("获取热门帖子失败：" + e.getMessage());
        }
    }

    @Override
    public CommonResp<List<PostListDTO>> getLatestPosts(int limit) {
        try {
            List<PostListDTO> latestPosts = postMapper.selectLatestPosts(limit);
            return CommonResp.success(latestPosts);
        } catch (Exception e) {
            return CommonResp.fail("获取最新帖子失败：" + e.getMessage());
        }
    }

    @Override
    public void incrementViewCount(Long postId) {
        postMapper.incrementViewCount(postId);
    }

    private String determineAttachmentType(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        if (extension.equals("jpg") || extension.equals("jpeg") || extension.equals("png") ||
                extension.equals("gif") || extension.equals("bmp")) {
            return "IMAGE";
        } else if (extension.equals("mp4") || extension.equals("avi") ||
                extension.equals("mov") || extension.equals("wmv")) {
            return "VIDEO";
        } else {
            return "FILE";
        }
    }

    private void updateTagPostCount(Long tagId) {
        LambdaQueryWrapper<PostTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostTag::getTagId, tagId);
        Long count = postTagMapper.selectCount(wrapper);

        Tag tag = new Tag();
        tag.setId(tagId);
        tag.setPostCount(Math.toIntExact(count));
        tagMapper.updateById(tag);
    }
}
