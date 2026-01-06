package com.example.guandan_review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.guandan_review.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    default List<Message> findByConversationIdAndNotDeleted(Long conversationId) {
        return selectList(new LambdaQueryWrapper<Message>()
                .eq(Message::getConversationId, conversationId)
                .eq(Message::getIsDeleted, 0)
                .orderByAsc(Message::getSequence));
    }

    default Integer findMaxSequenceByConversationId(Long conversationId) {
        Message maxMsg = selectOne(new LambdaQueryWrapper<Message>()
                .eq(Message::getConversationId, conversationId)
                .eq(Message::getIsDeleted, 0)
                .orderByDesc(Message::getSequence)
                .last("LIMIT 1"));
        return maxMsg == null ? -1 : maxMsg.getSequence();
    }

    @Select("SELECT m.*, i.source_name as fileName, i.original_content as fileUrl " +
            "FROM Message m " +
            "LEFT JOIN InputSource i ON m.input_source_id = i.id AND i.is_deleted = 0 " +
            "WHERE m.conversation_id = #{conversationId} AND m.is_deleted = 0 " +
            "ORDER BY m.sequence ASC")
    List<Message> findByConversationIdWithInputSource(Long conversationId);

    @Select("SELECT * FROM Message WHERE conversation_id = #{conversationId} AND sender_type = 'MODEL' ORDER BY send_time DESC LIMIT 1")
    Message findLatestModelMessage(Long conversationId);
}