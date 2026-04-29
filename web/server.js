const http = require('http');
const fs = require('fs');
const path = require('path');
const url = require('url');

const PORT = 8080;
const STATIC_DIR = path.join(__dirname, 'src/main/resources/static');
const CONFIG_DIR = path.join(__dirname, 'src/main/resources/config');

let gameState = {
    initialized: false,
    gameOver: false,
    gameOverMessage: null,
    players: [],
    messages: []
};

const characterConfig = {
    players: [
        { id: 'caocao', name: '曹操', maxHP: 4, sex: true, country: 'WEI', headImg: 'P_caocao', skills: ['奸雄', '护驾'] },
        { id: 'simayi', name: '司马懿', maxHP: 3, sex: true, country: 'WEI', headImg: 'P_simayi', skills: ['反馈', '鬼才'] },
        { id: 'guojia', name: '郭嘉', maxHP: 3, sex: true, country: 'WEI', headImg: 'P_guojia', skills: ['遗计', '天妒'] },
        { id: 'zhangliao', name: '张辽', maxHP: 4, sex: true, country: 'WEI', headImg: 'P_zhangliao', skills: ['突袭'] },
        { id: 'zhenji', name: '甄姬', maxHP: 3, sex: false, country: 'WEI', headImg: 'P_zhenji', skills: ['倾国', '洛神'] },
        { id: 'xuchu', name: '许褚', maxHP: 4, sex: true, country: 'WEI', headImg: 'P_xuchu', skills: ['裸衣'] },
        { id: 'xiahoudun', name: '夏侯惇', maxHP: 4, sex: true, country: 'WEI', headImg: 'P_xiahoudun', skills: ['刚烈'] },
        { id: 'liubei', name: '刘备', maxHP: 4, sex: true, country: 'SHU', headImg: 'P_liubei', skills: ['仁德', '激将'] },
        { id: 'guanyu', name: '关羽', maxHP: 4, sex: true, country: 'SHU', headImg: 'P_guanyu', skills: ['武圣'] },
        { id: 'zhangfei', name: '张飞', maxHP: 4, sex: true, country: 'SHU', headImg: 'P_zhangfei', skills: ['咆哮'] },
        { id: 'zhugeliang', name: '诸葛亮', maxHP: 3, sex: true, country: 'SHU', headImg: 'P_zhugeliang', skills: ['空城', '观星'] },
        { id: 'zhaoyun', name: '赵云', maxHP: 4, sex: true, country: 'SHU', headImg: 'P_zhaoyun', skills: ['龙胆'] },
        { id: 'machao', name: '马超', maxHP: 4, sex: true, country: 'SHU', headImg: 'P_machao', skills: ['铁骑', '马术'] },
        { id: 'huangyueying', name: '黄月英', maxHP: 3, sex: false, country: 'SHU', headImg: 'P_huangyueying', skills: ['集智', '奇才'] },
        { id: 'sunquan', name: '孙权', maxHP: 4, sex: true, country: 'WU', headImg: 'P_sunquan', skills: ['制衡', '救援'] },
        { id: 'zhouyu', name: '周瑜', maxHP: 3, sex: true, country: 'WU', headImg: 'P_zhouyu', skills: ['英姿', '反间'] },
        { id: 'luxun', name: '陆逊', maxHP: 3, sex: true, country: 'WU', headImg: 'P_luxun', skills: ['连营', '谦逊'] },
        { id: 'huanggai', name: '黄盖', maxHP: 4, sex: true, country: 'WU', headImg: 'P_huanggai', skills: ['苦肉'] },
        { id: 'ganning', name: '甘宁', maxHP: 4, sex: true, country: 'WU', headImg: 'P_ganning', skills: ['奇袭'] },
        { id: 'lvmeng', name: '吕蒙', maxHP: 4, sex: true, country: 'WU', headImg: 'P_lvmeng', skills: ['克己'] },
        { id: 'daqiao', name: '大乔', maxHP: 3, sex: false, country: 'WU', headImg: 'P_daqiao', skills: ['流离', '国色'] },
        { id: 'sunshangxiang', name: '孙尚香', maxHP: 3, sex: false, country: 'WU', headImg: 'P_sunshangxiang', skills: ['结姻', '枭姬'] },
        { id: 'lvbu', name: '吕布', maxHP: 4, sex: true, country: 'QUN', headImg: 'P_lvbu', skills: ['无双'] },
        { id: 'diaochan', name: '貂蝉', maxHP: 3, sex: false, country: 'QUN', headImg: 'P_diaochan', skills: ['离间', '闭月'] },
        { id: 'huatuo', name: '华佗', maxHP: 3, sex: true, country: 'QUN', headImg: 'P_huatuo', skills: ['青囊', '急救'] }
    ],
    cards: [
        { name: '杀', type: 1, category: '基础牌' },
        { name: '闪', type: 2, category: '基础牌' },
        { name: '桃', type: 3, category: '基础牌' },
        { name: '决斗', type: 10, category: '锦囊牌' },
        { name: '乐不思蜀', type: 20, category: '延时锦囊' },
        { name: '借刀杀人', type: 30, category: '锦囊牌' },
        { name: '无懈可击', type: 40, category: '锦囊牌' },
        { name: '桃园结义', type: 50, category: '锦囊牌' },
        { name: '万箭齐发', type: 60, category: '锦囊牌' },
        { name: '闪电', type: 70, category: '延时锦囊' },
        { name: '南蛮入侵', type: 80, category: '锦囊牌' },
        { name: '无中生有', type: 90, category: '锦囊牌' },
        { name: '五谷丰登', type: 100, category: '锦囊牌' },
        { name: '过河拆桥', type: 110, category: '锦囊牌' },
        { name: '顺手牵羊', type: 120, category: '锦囊牌' }
    ]
};

const countryNames = {
    'WEI': '魏',
    'SHU': '蜀',
    'WU': '吴',
    'QUN': '群'
};

const identityNames = {
    'ZHUGONG': '主公',
    'ZHONGCHEN': '忠臣',
    'FANZEI': '反贼',
    'NEIJIAN': '内奸'
};

const colorNames = {
    1: '黑桃',
    2: '红桃',
    3: '方块',
    4: '梅花'
};

function getCountryName(code) {
    return countryNames[code] || code;
}

function generateHandCards(count = 4) {
    const cards = [];
    const cardTypes = [
        { name: '杀', type: 1 },
        { name: '闪', type: 2 },
        { name: '桃', type: 3 },
        { name: '决斗', type: 10 },
        { name: '过河拆桥', type: 110 },
        { name: '无中生有', type: 90 }
    ];
    
    for (let i = 0; i < count; i++) {
        const cardType = cardTypes[Math.floor(Math.random() * cardTypes.length)];
        const colorVal = Math.floor(Math.random() * 4) + 1;
        const number = Math.floor(Math.random() * 13) + 1;
        
        cards.push({
            name: cardType.name,
            type: cardType.type,
            number: number,
            color: colorNames[colorVal]
        });
    }
    
    return cards;
}

function handleCardUse(data) {
    const playerIndex = data.playerIndex || 0;
    const cardIndex = data.cardIndex;
    const card = data.card;
    
    if (playerIndex < 0 || playerIndex >= gameState.players.length) {
        return { success: false, message: '玩家索引无效' };
    }
    
    const player = gameState.players[playerIndex];
    
    if (!player.handCards || player.handCards.length === 0) {
        return { success: false, message: '没有手牌' };
    }
    
    if (cardIndex < 0 || cardIndex >= player.handCards.length) {
        return { success: false, message: '卡牌索引无效' };
    }
    
    const cardToUse = player.handCards[cardIndex];
    
    if (!cardToUse) {
        return { success: false, message: '卡牌不存在' };
    }
    
    const validation = validateCardUse(cardToUse, player, playerIndex);
    if (!validation.canUse) {
        return { success: false, message: validation.message };
    }
    
    player.handCards.splice(cardIndex, 1);
    player.handCardCount = player.handCards.length;
    
    const message = handleCardEffect(player, cardToUse, playerIndex);
    
    return { 
        success: true, 
        message: message,
        usedCard: cardToUse
    };
}

const CARD_RULES = {
    1: { name: '杀', canUse: true, needTarget: true, description: '出牌阶段使用，对攻击范围内的一名角色造成1点伤害' },
    2: { name: '闪', canUse: false, needTarget: false, description: '不能主动使用，只能响应【杀】或【万箭齐发】' },
    3: { name: '桃', canUse: true, needTarget: false, description: '出牌阶段使用，恢复1点血量' },
    10: { name: '决斗', canUse: true, needTarget: true, description: '出牌阶段使用，与一名其他角色决斗' },
    20: { name: '乐不思蜀', canUse: true, needTarget: true, description: '延时锦囊，出牌阶段对一名其他角色使用' },
    30: { name: '借刀杀人', canUse: true, needTarget: true, description: '出牌阶段使用，让一名装备区有武器的角色对另一名角色使用【杀】' },
    40: { name: '无懈可击', canUse: false, needTarget: false, description: '不能主动使用，只能响应锦囊牌' },
    50: { name: '桃园结义', canUse: true, needTarget: false, description: '出牌阶段使用，所有存活角色各恢复1点血量' },
    60: { name: '万箭齐发', canUse: true, needTarget: false, description: '出牌阶段使用，所有其他角色需要打出【闪】，否则受到1点伤害' },
    70: { name: '闪电', canUse: true, needTarget: false, description: '延时锦囊，出牌阶段使用，放置在判定区' },
    80: { name: '南蛮入侵', canUse: true, needTarget: false, description: '出牌阶段使用，所有其他角色需要打出【杀】，否则受到1点伤害' },
    90: { name: '无中生有', canUse: true, needTarget: false, description: '出牌阶段使用，摸2张牌' },
    100: { name: '五谷丰登', canUse: true, needTarget: false, description: '出牌阶段使用，所有存活角色各选择一张牌' },
    110: { name: '过河拆桥', canUse: true, needTarget: true, description: '出牌阶段使用，弃置一名其他角色的一张牌' },
    120: { name: '顺手牵羊', canUse: true, needTarget: true, description: '出牌阶段使用，获得距离1以内的一名角色的一张牌' }
};

function validateCardUse(card, player, playerIndex) {
    const rule = CARD_RULES[card.type];
    
    if (!rule) {
        return { canUse: false, message: `未知的卡牌类型: ${card.type}` };
    }
    
    if (!rule.canUse) {
        return { 
            canUse: false, 
            message: `【${card.name}】${rule.description}，不能主动使用！` 
        };
    }
    
    if (card.type === 1) {
        if (!player.shaCountThisTurn) {
            player.shaCountThisTurn = 0;
        }
        
        if (player.shaCountThisTurn >= 1) {
            return { 
                canUse: false, 
                message: '本回合已经使用过【杀】了！' 
            };
        }
        
        player.shaCountThisTurn++;
    }
    
    if (card.type === 3) {
        if (player.curHP >= player.maxHP) {
            return { 
                canUse: false, 
                message: '血量已满，不需要使用【桃】！' 
            };
        }
    }
    
    return { canUse: true, message: '' };
}

function handleCardEffect(player, card, playerIndex) {
    let message = '';
    
    switch (card.type) {
        case 1:
            message = handleShaCard(player, card, playerIndex);
            break;
        case 2:
            message = `[${player.name}] 使用了【闪】`;
            gameState.messages.push(message);
            break;
        case 3:
            message = handleTaoCard(player, card);
            break;
        case 10:
            message = handleJueDouCard(player, card, playerIndex);
            break;
        case 90:
            message = handleWuZhongShengYouCard(player, card);
            break;
        case 110:
            message = handleGuoHeChaiQiaoCard(player, card, playerIndex);
            break;
        case 120:
            message = handleShunShouQianYangCard(player, card, playerIndex);
            break;
        case 50:
            message = handleTaoYuanJieYiCard(player, card);
            break;
        case 60:
            message = handleWanJianQiFaCard(player, card, playerIndex);
            break;
        case 80:
            message = handleNanManRuQinCard(player, card, playerIndex);
            break;
        default:
            message = `[${player.name}] 使用了【${card.name}】`;
            gameState.messages.push(message);
    }
    
    return message;
}

function handleShaCard(player, card, playerIndex) {
    const aliveEnemies = gameState.players.filter((p, i) => 
        i !== playerIndex && !p.isDead
    );
    
    if (aliveEnemies.length === 0) {
        const message = `[${player.name}] 使用了【杀】，但没有目标`;
        gameState.messages.push(message);
        return message;
    }
    
    const target = aliveEnemies[Math.floor(Math.random() * aliveEnemies.length)];
    const targetIndex = gameState.players.indexOf(target);
    
    const needShan = Math.random() > 0.5;
    
    if (needShan) {
        const message = `[${player.name}] 对 [${target.name}] 使用了【杀】，[${target.name}] 响应【闪】`;
        gameState.messages.push(message);
        return message;
    } else {
        target.curHP = Math.max(0, target.curHP - 1);
        const message = `[${player.name}] 对 [${target.name}] 使用了【杀】，造成 1 点伤害！[${target.name}] 剩余血量: ${target.curHP}`;
        gameState.messages.push(message);
        
        if (target.curHP <= 0) {
            target.isDead = true;
            const deathMessage = `[${target.name}] 阵亡了！`;
            gameState.messages.push(deathMessage);
            checkGameOver();
        }
        
        return message;
    }
}

function handleTaoCard(player, card) {
    if (player.curHP < player.maxHP) {
        player.curHP = Math.min(player.maxHP, player.curHP + 1);
        const message = `[${player.name}] 使用了【桃】，恢复 1 点血量，当前血量: ${player.curHP}/${player.maxHP}`;
        gameState.messages.push(message);
        return message;
    } else {
        const message = `[${player.name}] 使用了【桃】，但血量已满`;
        gameState.messages.push(message);
        return message;
    }
}

function handleJueDouCard(player, card, playerIndex) {
    const aliveEnemies = gameState.players.filter((p, i) => 
        i !== playerIndex && !p.isDead
    );
    
    if (aliveEnemies.length === 0) {
        const message = `[${player.name}] 使用了【决斗】，但没有目标`;
        gameState.messages.push(message);
        return message;
    }
    
    const target = aliveEnemies[Math.floor(Math.random() * aliveEnemies.length)];
    
    const message = `[${player.name}] 对 [${target.name}] 使用了【决斗】！`;
    gameState.messages.push(message);
    
    const playerWin = Math.random() > 0.5;
    
    if (playerWin) {
        target.curHP = Math.max(0, target.curHP - 1);
        const resultMessage = `[${target.name}] 决斗失败，受到 1 点伤害！剩余血量: ${target.curHP}`;
        gameState.messages.push(resultMessage);
        
        if (target.curHP <= 0) {
            target.isDead = true;
            gameState.messages.push(`[${target.name}] 阵亡了！`);
            checkGameOver();
        }
        
        return message + ' ' + resultMessage;
    } else {
        player.curHP = Math.max(0, player.curHP - 1);
        const resultMessage = `[${player.name}] 决斗失败，受到 1 点伤害！剩余血量: ${player.curHP}`;
        gameState.messages.push(resultMessage);
        
        if (player.curHP <= 0) {
            player.isDead = true;
            gameState.messages.push(`[${player.name}] 阵亡了！`);
            checkGameOver();
        }
        
        return message + ' ' + resultMessage;
    }
}

function handleWuZhongShengYouCard(player, card) {
    const newCards = generateHandCards(2);
    player.handCards.push(...newCards);
    player.handCardCount = player.handCards.length;
    
    const message = `[${player.name}] 使用了【无中生有】，摸了 2 张牌！当前手牌数: ${player.handCardCount}`;
    gameState.messages.push(message);
    return message;
}

function handleGuoHeChaiQiaoCard(player, card, playerIndex) {
    const aliveEnemiesWithCards = gameState.players.filter((p, i) => 
        i !== playerIndex && !p.isDead && p.handCards && p.handCards.length > 0
    );
    
    if (aliveEnemiesWithCards.length === 0) {
        const message = `[${player.name}] 使用了【过河拆桥】，但没有可拆的目标`;
        gameState.messages.push(message);
        return message;
    }
    
    const target = aliveEnemiesWithCards[Math.floor(Math.random() * aliveEnemiesWithCards.length)];
    
    if (target.handCards.length > 0) {
        const removedCard = target.handCards.splice(Math.floor(Math.random() * target.handCards.length), 1)[0];
        target.handCardCount = target.handCards.length;
        
        const message = `[${player.name}] 对 [${target.name}] 使用了【过河拆桥】，弃置了 [${target.name}] 的一张【${removedCard.name}】`;
        gameState.messages.push(message);
        return message;
    }
    
    const message = `[${player.name}] 使用了【过河拆桥】`;
    gameState.messages.push(message);
    return message;
}

function handleShunShouQianYangCard(player, card, playerIndex) {
    const aliveEnemiesWithCards = gameState.players.filter((p, i) => 
        i !== playerIndex && !p.isDead && p.handCards && p.handCards.length > 0
    );
    
    if (aliveEnemiesWithCards.length === 0) {
        const message = `[${player.name}] 使用了【顺手牵羊】，但没有可牵的目标`;
        gameState.messages.push(message);
        return message;
    }
    
    const target = aliveEnemiesWithCards[Math.floor(Math.random() * aliveEnemiesWithCards.length)];
    
    if (target.handCards.length > 0) {
        const takenCard = target.handCards.splice(Math.floor(Math.random() * target.handCards.length), 1)[0];
        target.handCardCount = target.handCards.length;
        
        player.handCards.push(takenCard);
        player.handCardCount = player.handCards.length;
        
        const message = `[${player.name}] 对 [${target.name}] 使用了【顺手牵羊】，获得了一张【${takenCard.name}】`;
        gameState.messages.push(message);
        return message;
    }
    
    const message = `[${player.name}] 使用了【顺手牵羊】`;
    gameState.messages.push(message);
    return message;
}

function handleTaoYuanJieYiCard(player, card) {
    gameState.players.forEach(p => {
        if (!p.isDead && p.curHP < p.maxHP) {
            p.curHP = Math.min(p.maxHP, p.curHP + 1);
        }
    });
    
    const message = `[${player.name}] 使用了【桃园结义】，所有存活玩家各恢复 1 点血量！`;
    gameState.messages.push(message);
    return message;
}

function handleWanJianQiFaCard(player, card, playerIndex) {
    const message = `[${player.name}] 使用了【万箭齐发】！`;
    gameState.messages.push(message);
    
    gameState.players.forEach((p, i) => {
        if (i !== playerIndex && !p.isDead) {
            const needShan = Math.random() > 0.5;
            
            if (!needShan) {
                p.curHP = Math.max(0, p.curHP - 1);
                gameState.messages.push(`[${p.name}] 没有【闪】，受到 1 点伤害！剩余血量: ${p.curHP}`);
                
                if (p.curHP <= 0) {
                    p.isDead = true;
                    gameState.messages.push(`[${p.name}] 阵亡了！`);
                }
            } else {
                gameState.messages.push(`[${p.name}] 响应了【闪】`);
            }
        }
    });
    
    checkGameOver();
    return message;
}

function handleNanManRuQinCard(player, card, playerIndex) {
    const message = `[${player.name}] 使用了【南蛮入侵】！`;
    gameState.messages.push(message);
    
    gameState.players.forEach((p, i) => {
        if (i !== playerIndex && !p.isDead) {
            const needSha = Math.random() > 0.5;
            
            if (!needSha) {
                p.curHP = Math.max(0, p.curHP - 1);
                gameState.messages.push(`[${p.name}] 没有【杀】，受到 1 点伤害！剩余血量: ${p.curHP}`);
                
                if (p.curHP <= 0) {
                    p.isDead = true;
                    gameState.messages.push(`[${p.name}] 阵亡了！`);
                }
            } else {
                gameState.messages.push(`[${p.name}] 响应了【杀】`);
            }
        }
    });
    
    checkGameOver();
    return message;
}

function checkGameOver() {
    const players = gameState.players;
    
    if (players.length === 0) return;
    
    const boss = players[0];
    const alivePlayers = players.filter(p => !p.isDead);
    
    if (boss.isDead) {
        const fanzeiAlive = players.some(p => p.identity === '反贼' && !p.isDead);
        
        if (fanzeiAlive) {
            gameState.gameOver = true;
            gameState.gameOverMessage = '反贼获胜！主公阵亡，反贼推翻了统治！';
            gameState.messages.push('游戏结束：反贼获胜！');
        } else {
            const neijianAlive = players.some(p => p.identity === '内奸' && !p.isDead);
            
            if (neijianAlive && alivePlayers.length === 1) {
                gameState.gameOver = true;
                gameState.gameOverMessage = '内奸获胜！内奸成功清除了所有对手！';
                gameState.messages.push('游戏结束：内奸获胜！');
            } else {
                gameState.gameOver = true;
                gameState.gameOverMessage = '内奸/反贼获胜？主公阵亡但局势复杂。';
                gameState.messages.push('游戏结束：主公阵亡！');
            }
        }
        return;
    }
    
    const fanzeiAlive = players.some(p => p.identity === '反贼' && !p.isDead);
    const neijianAlive = players.some(p => p.identity === '内奸' && !p.isDead);
    
    if (!fanzeiAlive && !neijianAlive) {
        gameState.gameOver = true;
        gameState.gameOverMessage = '主公和忠臣获胜！所有反贼和内奸都被消灭了！';
        gameState.messages.push('游戏结束：主公忠臣获胜！');
    }
}

const server = http.createServer((req, res) => {
    const parsedUrl = url.parse(req.url, true);
    const pathname = parsedUrl.pathname;

    res.setHeader('Access-Control-Allow-Origin', '*');
    res.setHeader('Access-Control-Allow-Methods', 'GET, POST, OPTIONS');
    res.setHeader('Access-Control-Allow-Headers', 'Content-Type');

    if (req.method === 'OPTIONS') {
        res.writeHead(200);
        res.end();
        return;
    }

    if (pathname.startsWith('/api/')) {
        handleAPI(req, res, pathname, parsedUrl);
        return;
    }

    serveStatic(req, res, pathname);
});

function handleAPI(req, res, pathname, parsedUrl) {
    let body = '';
    
    req.on('data', chunk => {
        body += chunk.toString();
    });

    req.on('end', () => {
        let response = {};

        if (pathname === '/api/players') {
            response = characterConfig.players.map(p => ({
                id: p.id,
                name: p.name,
                maxHP: p.maxHP,
                sex: p.sex,
                country: getCountryName(p.country),
                headImg: p.headImg,
                skills: p.skills
            }));
        } else if (pathname.startsWith('/api/player/')) {
            const playerId = pathname.replace('/api/player/', '');
            const player = characterConfig.players.find(p => p.id === playerId);
            if (player) {
                response = {
                    id: player.id,
                    name: player.name,
                    maxHP: player.maxHP,
                    sex: player.sex ? '男' : '女',
                    country: getCountryName(player.country),
                    headImg: player.headImg,
                    skills: player.skills,
                    immuneCards: []
                };
            } else {
                response = { success: false, message: '武将不存在' };
            }
        } else if (pathname === '/api/cards') {
            response = characterConfig.cards;
        } else if (pathname === '/api/game/state') {
            response = {
                gameOver: gameState.gameOver,
                gameOverMessage: gameState.gameOverMessage,
                playerCount: gameState.players.length,
                initialized: gameState.initialized,
                players: gameState.players
            };
        } else if (pathname === '/api/game/messages') {
            response = [...gameState.messages];
            gameState.messages = [];
        } else if (pathname === '/api/game/init' && req.method === 'POST') {
            try {
                const data = JSON.parse(body || '{}');
                const selectedIds = data.players || ['liubei', 'guanyu', 'zhangfei', 'zhugeliang', 'caocao'];
                
                gameState.players = [];
                const identities = ['ZHUGONG', 'ZHONGCHEN', 'NEIJIAN', 'FANZEI', 'FANZEI'];
                
                selectedIds.forEach((id, index) => {
                    const player = characterConfig.players.find(p => p.id === id);
                    if (player) {
                        const isBoss = index === 0;
                        gameState.players.push({
                            name: player.name,
                            maxHP: isBoss ? player.maxHP + 1 : player.maxHP,
                            curHP: isBoss ? player.maxHP + 1 : player.maxHP,
                            country: getCountryName(player.country),
                            identity: identityNames[identities[index]],
                            isAI: index > 0,
                            isDead: false,
                            handCardCount: 4,
                            stageNum: 0,
                            headImg: player.headImg,
                            handCards: generateHandCards(4)
                        });
                    }
                });

                gameState.initialized = true;
                gameState.gameOver = false;
                gameState.gameOverMessage = null;
                gameState.messages = ['游戏初始化成功！', '玩家列表:'];
                gameState.players.forEach(p => {
                    gameState.messages.push(`  ${p.name} (${p.identity})`);
                });
                
                response = { success: true, message: '游戏初始化成功' };
            } catch (e) {
                response = { success: false, message: e.message };
            }
        } else if (pathname === '/api/game/start' && req.method === 'POST') {
            if (gameState.initialized) {
                gameState.messages.push('游戏开始！');
                gameState.messages.push('主公回合开始...');
                response = { success: true, message: '游戏已开始' };
            } else {
                response = { success: false, message: '游戏未初始化' };
            }
        } else if (pathname === '/api/game/action' && req.method === 'POST') {
            try {
                const data = JSON.parse(body || '{}');
                
                if (data.action === 'useCard') {
                    const result = handleCardUse(data);
                    response = result;
                } else {
                    gameState.messages.push(`执行动作: ${data.action || '未知'}`);
                    response = { success: true, message: '动作已接收' };
                }
            } catch (e) {
                response = { success: false, message: e.message };
            }
        } else {
            response = { success: false, message: '未知的API路径: ' + pathname };
        }

        res.setHeader('Content-Type', 'application/json; charset=utf-8');
        res.writeHead(200);
        res.end(JSON.stringify(response, null, 2));
    });
}

function serveStatic(req, res, pathname) {
    let filePath = path.join(STATIC_DIR, pathname === '/' ? 'index.html' : pathname);

    const extname = path.extname(filePath);
    const contentTypes = {
        '.html': 'text/html; charset=utf-8',
        '.css': 'text/css; charset=utf-8',
        '.js': 'application/javascript; charset=utf-8',
        '.json': 'application/json; charset=utf-8',
        '.png': 'image/png',
        '.jpg': 'image/jpeg',
        '.jpeg': 'image/jpeg',
        '.gif': 'image/gif',
        '.ico': 'image/x-icon'
    };

    const contentType = contentTypes[extname] || 'application/octet-stream';

    fs.readFile(filePath, (err, data) => {
        if (err) {
            if (err.code === 'ENOENT') {
                res.writeHead(404);
                res.end('404 - 页面未找到');
            } else {
                res.writeHead(500);
                res.end('500 - 服务器错误');
            }
        } else {
            res.setHeader('Content-Type', contentType);
            res.writeHead(200);
            res.end(data);
        }
    });
}

server.listen(PORT, () => {
    console.log('========================================');
    console.log('  三国杀 Web版服务器已启动');
    console.log('========================================');
    console.log('');
    console.log(`请在浏览器中访问: http://localhost:${PORT}`);
    console.log('');
    console.log('按 Ctrl+C 停止服务器');
    console.log('');
});
