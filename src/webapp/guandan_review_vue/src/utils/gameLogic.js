// 牌型定义
export const CARD_TYPES = {
    SINGLE: '单张',
    PAIR: '对子',
    TRIPLE: '三同张',
    BOMB_4: '四连炸',
    BOMB_5: '五连炸',
    BOMB_6: '六连炸',
    BOMB_7: '七连炸',
    BOMB_8: '八连炸',
    THREE_WITH_TWO: '三带二',
    STRAIGHT: '顺子',
    STRAIGHT_FLUSH: '同花顺',
    STEEL_PLATE: '钢板',
    ROYAL_BOMB: '天王炸',
    UNKNOWN: '未知'
}

// 牌值排序
const RANK_ORDER = {
    '2': 2, '3': 3, '4': 4, '5': 5, '6': 6, '7': 7, '8': 8, '9': 9,
    '10': 10, 'J': 11, 'Q': 12, 'K': 13, 'A': 14
}

// 识别牌型
export function identifyCardType(cards, levelCard = '') {
    if (!cards || cards.length === 0) return CARD_TYPES.UNKNOWN

    const jokers = cards.filter(c => c.suit.includes('joker'))
    const normalCards = cards.filter(c => !c.suit.includes('joker'))
    const wildcards = normalCards.filter(c => c.suit === 'hearts' && c.rank === levelCard)
    const realCards = normalCards.filter(c => !(c.suit === 'hearts' && c.rank === levelCard))
    const wcCount = wildcards.length
    const jokerCount = jokers.length
    const hasJoker = jokerCount > 0

    // 天王炸（四王）
    if (cards.length === 4) {
        const blackJ = jokers.filter(c => c.suit === 'joker-black').length
        const redJ = jokers.filter(c => c.suit === 'joker-red').length
        if (blackJ === 2 && redJ === 2) {
            return CARD_TYPES.ROYAL_BOMB
        }
    }

    const valueMap = new Map()
    realCards.forEach(card => {
        const value = RANK_ORDER[card.rank]
        if (value === undefined) return
        valueMap.set(value, (valueMap.get(value) || 0) + 1)
    })

    const values = Array.from(valueMap.keys()).sort((a, b) => a - b)
    const counts = Array.from(valueMap.values()).sort((a, b) => b - a)

    switch (cards.length) {
        case 1: return CARD_TYPES.SINGLE
        case 2:
            if (jokerCount === 2) return CARD_TYPES.PAIR
            if (values.length === 1 && (counts[0] + wcCount) === 2) return CARD_TYPES.PAIR
            break
        case 3:
            if (values.length === 1 && (counts[0] + wcCount) === 3) return CARD_TYPES.TRIPLE
            break
        case 4:
            if (values.length === 1 && (counts[0] + wcCount) === 4) return CARD_TYPES.BOMB_4
            break
        case 5:
            if (values.length === 1 && (counts[0] + wcCount) === 5) return CARD_TYPES.BOMB_5
            if (!hasJoker) {
                if (isStraight(values, wcCount)) {
                    if (isSameSuit(normalCards)) {
                        return CARD_TYPES.STRAIGHT_FLUSH
                    }
                    return CARD_TYPES.STRAIGHT
                }
            }
            if (values.length <= 2 && !hasJoker) {
                if ((counts[0] >= 3 || counts[0] + wcCount >= 3) &&
                    (counts.length > 1 && (counts[1] >= 2 || counts[1] + (wcCount - (counts[0] >= 3 ? 0 : 3 - counts[0])) >= 2) ||
                        (counts[0] + wcCount >= 5))) {
                    return CARD_TYPES.THREE_WITH_TWO
                }
            }
            break
        case 6:
            if (values.length === 1 && (counts[0] + wcCount) === 6) return CARD_TYPES.BOMB_6
            if (!hasJoker) {
                // 钢板（两个三张）
                if (values.length === 2 &&
                    ((counts[0] + wcCount) === 3 && (counts[1] + (wcCount - (counts[0] === 3 ? 0 : 3 - counts[0]))) === 3) &&
                    Math.abs(values[0] - values[1]) === 1) {
                    return CARD_TYPES.STEEL_PLATE
                }
            }
            break
        case 7:
            if (values.length === 1 && (counts[0] + wcCount) === 7) return CARD_TYPES.BOMB_7
            break
        case 8:
            if (values.length === 1 && (counts[0] + wcCount) === 8) return CARD_TYPES.BOMB_8
            break
    }

    return CARD_TYPES.UNKNOWN
}

// 顺子判断
function isStraight(sortedUniqueValues, wildcardCount) {
    const totalCardsNeeded = 5
    const totalAvailableCards = sortedUniqueValues.length + wildcardCount

    if (totalAvailableCards < totalCardsNeeded) {
        return false
    }

    if (sortedUniqueValues.length === 0) {
        return wildcardCount >= totalCardsNeeded
    }

    for (let i = 0; i < sortedUniqueValues.length; i++) {
        let currentWildcards = wildcardCount
        let currentSequenceLength = 1
        let nextExpectedValue = sortedUniqueValues[i] + 1

        for (let j = i + 1; j < sortedUniqueValues.length; j++) {
            const currentValue = sortedUniqueValues[j]

            if (currentValue === nextExpectedValue) {
                currentSequenceLength++
                nextExpectedValue++
            } else if (currentValue > nextExpectedValue) {
                const gaps = currentValue - nextExpectedValue
                if (currentWildcards >= gaps) {
                    currentWildcards -= gaps
                    currentSequenceLength += gaps + 1
                    nextExpectedValue = currentValue + 1
                } else {
                    break
                }
            }
        }

        if (currentSequenceLength < totalCardsNeeded) {
            const needed = totalCardsNeeded - currentSequenceLength
            if (currentWildcards >= needed) {
                return true
            }
        } else {
            return true
        }
    }

    return false
}

// 同花色判断
function isSameSuit(normalCards) {
    if (normalCards.length === 0) return false
    const firstCard = normalCards.find(card => !(card.suit === 'hearts' && card.rank === levelCard)) || normalCards[0]
    const targetSuit = firstCard.suit

    return normalCards.every(card => {
        if (card.suit === 'hearts' && card.rank === levelCard) {
            return true
        }
        return card.suit === targetSuit
    })
}

// 排序手牌
export function sortHand(hand) {
    const SUIT_ORDER = { clubs: 1, diamonds: 2, hearts: 3, spades: 4, joker: 5 }
    const RANK_ORDER = { '2': 2, '3': 3, '4': 4, '5': 5, '6': 6, '7': 7, '8': 8, '9': 9, '10': 10, 'J': 11, 'Q': 12, 'K': 13, 'A': 14, 'joker-black': 15, 'joker-red': 16 }

    hand.sort((a, b) => {
        const isAJoker = (card) => card.suit === 'joker-red' || card.suit === 'joker-black'
        const aIsJoker = isAJoker(a)
        const bIsJoker = isAJoker(b)

        if (!aIsJoker && !bIsJoker) {
            if (SUIT_ORDER[a.suit] !== SUIT_ORDER[b.suit]) {
                return SUIT_ORDER[a.suit] - SUIT_ORDER[b.suit]
            }
            return RANK_ORDER[a.rank] - RANK_ORDER[b.rank]
        } else if (aIsJoker && !bIsJoker) return 1
        else if (!aIsJoker && bIsJoker) return -1
        else return RANK_ORDER[a.suit] - RANK_ORDER[b.suit]
    })
}