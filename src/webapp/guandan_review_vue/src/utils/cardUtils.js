// 生成一副完整的牌
export function generateDeck() {
    const SUITS = {
        spades: '♠',
        hearts: '♥',
        clubs: '♣',
        diamonds: '♦'
    }

    const RANKS = ['2', '3', '4', '5', '6', '7', '8', '9', '10', 'J', 'Q', 'K', 'A']

    let deck = []
    for (const suitKey in SUITS) {
        for (const rank of RANKS) {
            deck.push({
                id: `${suitKey}-${rank}`,
                suit: suitKey,
                rank: rank,
                displayText: `${rank}${SUITS[suitKey]}`
            })
        }
    }

    return deck
}

// 洗牌算法
export function shuffleDeck(deck) {
    const shuffled = [...deck]
    for (let i = shuffled.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1))
        ;[shuffled[i], shuffled[j]] = [shuffled[j], shuffled[i]]
    }
    return shuffled
}

// 发牌
export function dealCards(deck, players) {
    const playerCount = players.length
    const cardsPerPlayer = Math.floor(deck.length / playerCount)

    const dealtCards = {}
    players.forEach((player, index) => {
        const start = index * cardsPerPlayer
        const end = start + cardsPerPlayer
        dealtCards[player] = deck.slice(start, end)
    })

    return dealtCards
}

// 获取花色符号
export function getSuitSymbol(suit) {
    const symbols = {
        spades: '♠',
        hearts: '♥',
        clubs: '♣',
        diamonds: '♦'
    }
    return symbols[suit] || ''
}

// 获取牌的颜色类名
export function getCardColorClass(suit) {
    if (suit === 'hearts' || suit === 'diamonds') {
        return 'text-red-600'
    } else if (suit === 'spades' || suit === 'clubs') {
        return 'text-black'
    } else if (suit === 'joker-red') {
        return 'text-red-500'
    } else if (suit === 'joker-black') {
        return 'text-gray-800'
    }
    return 'text-gray-700'
}