class SanguoshaGame {
    constructor() {
        this.apiBase = '/api';
        this.players = [];
        this.selectedCharacters = [];
        this.currentPlayer = null;
        this.gameState = 'select';
        this.selectedCards = [];
        this.messagePollingInterval = null;
        
        this.init();
    }

    init() {
        this.bindEvents();
        this.loadCharacters();
    }

    bindEvents() {
        document.querySelectorAll('.filter-btn').forEach(btn => {
            btn.addEventListener('click', (e) => this.filterCharacters(e.target.dataset.country));
        });

        document.getElementById('btn-start-game').addEventListener('click', () => this.startGame());
        document.getElementById('btn-clear-select').addEventListener('click', () => this.clearSelection());

        document.getElementById('btn-use-card').addEventListener('click', () => this.useSelectedCard());
        document.getElementById('btn-skip').addEventListener('click', () => this.skipAction());
        document.getElementById('btn-cancel').addEventListener('click', () => this.cancelSelection());

        document.getElementById('btn-restart').addEventListener('click', () => this.restartGame());
    }

    async loadCharacters() {
        try {
            const response = await fetch(`${this.apiBase}/players`);
            this.players = await response.json();
            this.renderCharacterList();
        } catch (error) {
            console.error('加载武将失败:', error);
            this.addMessage('加载武将失败，请刷新页面重试', 'system');
        }
    }

    renderCharacterList(filter = 'all') {
        const container = document.getElementById('character-list');
        container.innerHTML = '';

        const filteredPlayers = filter === 'all' 
            ? this.players 
            : this.players.filter(p => p.country === this.getCountryName(filter));

        filteredPlayers.forEach(player => {
            const card = document.createElement('div');
            card.className = `character-card country-${this.getCountryCode(player.country)}`;
            card.dataset.id = player.id;
            
            const isSelected = this.selectedCharacters.findIndex(p => p.id === player.id) !== -1;
            if (isSelected) {
                card.classList.add('selected');
            }

            card.innerHTML = `
                <div class="avatar">
                    <img src="img/${player.headImg}.jpg" alt="${player.name}" onerror="this.style.display='none'">
                </div>
                <div class="name">${player.name}</div>
                <div class="country">${player.country}</div>
            `;

            card.addEventListener('click', () => this.toggleCharacterSelection(player));
            container.appendChild(card);
        });
    }

    getCountryName(code) {
        const map = {
            'WEI': '魏',
            'SHU': '蜀',
            'WU': '吴',
            'QUN': '群'
        };
        return map[code] || code;
    }

    getCountryCode(name) {
        const map = {
            '魏': 'WEI',
            '蜀': 'SHU',
            '吴': 'WU',
            '群': 'QUN'
        };
        return map[name] || name;
    }

    filterCharacters(country) {
        document.querySelectorAll('.filter-btn').forEach(btn => {
            btn.classList.toggle('active', btn.dataset.country === country);
        });
        this.renderCharacterList(country);
    }

    toggleCharacterSelection(player) {
        const index = this.selectedCharacters.findIndex(p => p.id === player.id);
        
        if (index !== -1) {
            this.selectedCharacters.splice(index, 1);
        } else if (this.selectedCharacters.length < 5) {
            this.selectedCharacters.push(player);
        } else {
            this.addMessage('最多只能选择5名武将', 'system');
            return;
        }

        this.updateSelectedList();
        this.renderCharacterList(document.querySelector('.filter-btn.active').dataset.country);
        this.updateStartButton();
    }

    updateSelectedList() {
        const container = document.getElementById('selected-list');
        container.innerHTML = '';

        this.selectedCharacters.forEach((player, index) => {
            const item = document.createElement('div');
            item.className = 'selected-item';
            item.innerHTML = `
                <span class="index">${index + 1}</span>
                <span>${player.name}</span>
                <span style="color: #888;">(${player.country})</span>
            `;
            container.appendChild(item);
        });
    }

    updateStartButton() {
        const btn = document.getElementById('btn-start-game');
        btn.disabled = this.selectedCharacters.length < 5;
    }

    clearSelection() {
        this.selectedCharacters = [];
        this.updateSelectedList();
        this.renderCharacterList(document.querySelector('.filter-btn.active').dataset.country);
        this.updateStartButton();
    }

    async startGame() {
        if (this.selectedCharacters.length < 5) {
            this.addMessage('请先选择5名武将', 'system');
            return;
        }

        try {
            const response = await fetch(`${this.apiBase}/game/init`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    players: this.selectedCharacters.map(p => p.id)
                })
            });

            const result = await response.json();
            
            if (result.success) {
                this.addMessage('游戏初始化成功！', 'system');
                this.showScreen('game');
                this.gameState = 'playing';
                this.startMessagePolling();
                await this.loadGameState();
                await this.actuallyStartGame();
            } else {
                this.addMessage('初始化失败: ' + result.message, 'system');
            }
        } catch (error) {
            console.error('启动游戏失败:', error);
            this.addMessage('启动游戏失败: ' + error.message, 'system');
        }
    }

    async actuallyStartGame() {
        try {
            const response = await fetch(`${this.apiBase}/game/start`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({})
            });

            const result = await response.json();
            if (result.success) {
                this.addMessage('游戏开始！', 'system');
            }
        } catch (error) {
            console.error('开始游戏失败:', error);
        }
    }

    startMessagePolling() {
        this.messagePollingInterval = setInterval(async () => {
            await this.pollMessages();
        }, 1000);
    }

    stopMessagePolling() {
        if (this.messagePollingInterval) {
            clearInterval(this.messagePollingInterval);
            this.messagePollingInterval = null;
        }
    }

    async pollMessages() {
        try {
            const response = await fetch(`${this.apiBase}/game/messages`);
            const messages = await response.json();
            
            messages.forEach(msg => {
                this.addMessage(msg, 'system');
            });

            await this.loadGameState();
        } catch (error) {
            console.error('获取消息失败:', error);
        }
    }

    async loadGameState() {
        try {
            const response = await fetch(`${this.apiBase}/game/state`);
            const state = await response.json();
            
            if (state.gameOver) {
                this.gameOver(state.gameOverMessage);
                return;
            }

            this.updatePlayerCards(state.players);
            document.getElementById('game-status').textContent = 
                state.initialized ? '游戏进行中' : '未开始';
            
            if (state.players && state.players.length > 0) {
                this.renderPlayerInfo(state.players);
            }
        } catch (error) {
            console.error('获取游戏状态失败:', error);
        }
    }

    renderPlayerInfo(players) {
        for (let i = 0; i < Math.min(players.length, 5); i++) {
            const playerEl = document.getElementById(`player-${i + 1}`);
            if (!playerEl) continue;

            const player = players[i];
            
            const avatar = playerEl.querySelector('.player-avatar');
            if (avatar) {
                avatar.src = `img/${player.headImg}.jpg`;
                avatar.onerror = function() {
                    this.style.display = 'none';
                };
            }

            const nameEl = playerEl.querySelector('.player-name');
            if (nameEl) nameEl.textContent = player.name;

            const identityEl = playerEl.querySelector('.player-identity');
            if (identityEl) identityEl.textContent = player.identity;

            const hpFill = playerEl.querySelector('.hp-fill');
            if (hpFill) {
                const hpPercent = (player.curHP / player.maxHP) * 100;
                hpFill.style.width = `${hpPercent}%`;
            }

            const hpText = playerEl.querySelector('.hp-text');
            if (hpText) {
                hpText.textContent = `${player.curHP}/${player.maxHP}`;
            }
        }
    }

    updatePlayerCards(players) {
        if (!players || players.length === 0) return;

        const mainPlayer = players[0];
        this.renderHandCards(mainPlayer.handCards);
    }

    renderHandCards(cards) {
        const container = document.getElementById('hand-cards');
        container.innerHTML = '';

        if (!cards) return;

        cards.forEach((card, index) => {
            const cardEl = document.createElement('div');
            const isRed = card.color === '红桃' || card.color === '方块';
            cardEl.className = `hand-card ${isRed ? 'red' : 'black'}`;
            cardEl.dataset.index = index;

            cardEl.innerHTML = `
                <div class="card-color">${card.color}</div>
                <div class="card-number">${this.getCardNumberDisplay(card.number)}</div>
                <div class="card-name">${card.name}</div>
            `;

            cardEl.addEventListener('click', () => this.selectCard(cardEl, card, index));
            container.appendChild(cardEl);
        });
    }

    getCardNumberDisplay(num) {
        switch (num) {
            case 1: return 'A';
            case 11: return 'J';
            case 12: return 'Q';
            case 13: return 'K';
            default: return num;
        }
    }

    selectCard(cardEl, card, index) {
        cardEl.classList.toggle('selected');
        
        const selectedIndex = this.selectedCards.findIndex(c => c.index === index);
        if (selectedIndex !== -1) {
            this.selectedCards.splice(selectedIndex, 1);
        } else {
            this.selectedCards.push({ card, index, element: cardEl });
        }
    }

    async useSelectedCard() {
        if (this.selectedCards.length === 0) {
            this.addMessage('请先选择要使用的卡牌', 'system');
            return;
        }

        const card = this.selectedCards[0].card;
        const cardIndex = this.selectedCards[0].index;
        
        this.addMessage(`尝试使用卡牌: ${card.name}`, 'system');
        
        try {
            const response = await fetch(`${this.apiBase}/game/action`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    action: 'useCard',
                    card: card,
                    cardIndex: cardIndex,
                    playerIndex: 0
                })
            });

            const result = await response.json();
            
            if (result.success) {
                this.addMessage(`成功使用卡牌: ${card.name}`, 'system');
                
                this.selectedCards.forEach(c => c.element.classList.remove('selected'));
                this.selectedCards = [];
                
                await this.loadGameState();
            } else {
                this.addMessage('使用卡牌失败: ' + result.message, 'system');
            }
        } catch (error) {
            console.error('使用卡牌失败:', error);
            this.addMessage('使用卡牌失败: ' + error.message, 'system');
        }
    }

    async skipAction() {
        this.addMessage('跳过当前动作', 'system');
        
        try {
            await fetch(`${this.apiBase}/game/action`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    action: 'skip'
                })
            });
        } catch (error) {
            console.error('发送动作失败:', error);
        }
    }

    cancelSelection() {
        this.selectedCards.forEach(c => c.element.classList.remove('selected'));
        this.selectedCards = [];
    }

    addMessage(message, type = 'normal') {
        const log = document.getElementById('message-log');
        const item = document.createElement('div');
        item.className = `message-item ${type}`;
        item.textContent = `[${this.getTime()}] ${message}`;
        log.insertBefore(item, log.firstChild);

        const items = log.querySelectorAll('.message-item');
        if (items.length > 100) {
            for (let i = 100; i < items.length; i++) {
                items[i].remove();
            }
        }
    }

    getTime() {
        const now = new Date();
        return `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}:${String(now.getSeconds()).padStart(2, '0')}`;
    }

    showScreen(screenName) {
        document.querySelectorAll('.screen').forEach(screen => {
            screen.classList.add('hidden');
        });
        document.getElementById(`${screenName}-screen`).classList.remove('hidden');
    }

    gameOver(message) {
        this.stopMessagePolling();
        this.gameState = 'over';
        
        document.getElementById('game-result').textContent = '游戏结束';
        document.getElementById('game-result-message').textContent = message;
        
        this.showScreen('game-over');
        this.addMessage('游戏结束: ' + message, 'system');
    }

    restartGame() {
        this.stopMessagePolling();
        this.selectedCharacters = [];
        this.selectedCards = [];
        this.gameState = 'select';
        
        document.getElementById('message-log').innerHTML = '';
        this.showScreen('select');
        this.clearSelection();
    }
}

document.addEventListener('DOMContentLoaded', () => {
    window.game = new SanguoshaGame();
});
