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
                gameState.messages.push(`执行动作: ${data.action || '未知'}`);
                response = { success: true, message: '动作已接收' };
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
