package ru.vsu.preferans.engine;

import ru.vsu.preferans.model.Card;
import ru.vsu.preferans.model.CardComparators;
import ru.vsu.preferans.model.Contract;
import ru.vsu.preferans.model.GameEvent;
import ru.vsu.preferans.model.GameSettings;
import ru.vsu.preferans.model.GameSnapshot;
import ru.vsu.preferans.model.PhaseType;
import ru.vsu.preferans.model.PlayedCard;
import ru.vsu.preferans.model.Player;
import ru.vsu.preferans.model.Suit;
import ru.vsu.preferans.phase.BiddingPhase;
import ru.vsu.preferans.phase.DealFinishedPhase;
import ru.vsu.preferans.phase.DiscardPhase;
import ru.vsu.preferans.phase.FinishedPhase;
import ru.vsu.preferans.phase.GamePhase;
import ru.vsu.preferans.phase.PlayingPhase;
import ru.vsu.preferans.phase.WhistPhase;
import ru.vsu.preferans.score.ScoreCalculator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Главная модель партии в преферанс.
 * В этом классе нет операций вывода в консоль: он меняет состояние и создаёт события.
 */
public class Game {
    private final List<Player> players = new ArrayList<>();
    private final List<GameEvent> events = new ArrayList<>();
    private final List<Card> talon = new ArrayList<>();
    private final List<PlayedCard> currentTrick = new ArrayList<>();
    private final Random random;
    private final GameSettings settings;
    private final int[][] whists = new int[3][3];
    private final boolean[] whistPlayers = new boolean[3];

    private GamePhase phase;
    private int dealNumber;
    private int dealerIndex = 2;
    private int currentPlayerIndex;
    private int declarerIndex = -1;
    private int completedTricks;
    private Contract contract;

    /** Создаёт партию с тремя стандартными ботами. */
    public Game(long seed, GameSettings settings) {
        this(seed, settings, List.of("Игрок 1", "Игрок 2", "Игрок 3"));
    }

    /** Создаёт партию с заданными именами трёх участников. */
    public Game(long seed, GameSettings settings, List<String> playerNames) {
        if (playerNames == null || playerNames.size() != 3) {
            throw new IllegalArgumentException("В этой версии преферанса должно быть ровно три игрока");
        }
        for (String name : playerNames) {
            players.add(new Player(name));
        }
        this.random = new Random(seed);
        this.settings = settings;
    }

    /** Начинает партию и раздаёт первую сдачу. Повторный запуск запрещён. */
    public void startParty() {
        if (phase != null) {
            throw new IllegalStateException("Партия уже была запущена");
        }
        startNewDeal();
    }

    /** Переходит к следующей сдаче после завершения предыдущей. */
    public void startNextDeal() {
        if (phase == null || phase.getType() != PhaseType.DEAL_FINISHED) {
            throw new IllegalStateException("Следующую сдачу можно начать только после завершения текущей");
        }
        startNewDeal();
    }

    private void startNewDeal() {
        dealNumber++;
        dealerIndex = (dealerIndex + 1) % 3;
        talon.clear();
        currentTrick.clear();
        completedTricks = 0;
        contract = null;
        declarerIndex = -1;
        for (int i = 0; i < 3; i++) {
            players.get(i).clearHand();
            whistPlayers[i] = false;
        }

        Deck deck = new Deck(random);
        List<Card> cards = deck.getCards();
        int cardIndex = 0;
        // 10 кругов раздачи по одной карте каждому участнику.
        for (int round = 0; round < 10; round++) {
            for (int offset = 1; offset <= 3; offset++) {
                int player = (dealerIndex + offset) % 3;
                players.get(player).addCard(cards.get(cardIndex++));
            }
        }
        // Последние две карты колоды — прикуп.
        talon.add(cards.get(cardIndex++));
        talon.add(cards.get(cardIndex));

        currentPlayerIndex = (dealerIndex + 1) % 3;
        phase = new BiddingPhase();
        addEvent("DEAL", "Сдача №" + dealNumber + ": карты розданы, сдающий — "
                + players.get(dealerIndex).getName());
    }

    /** Принимает заявку или null для паса. Возвращает события, появившиеся после действия. */
    public List<GameEvent> placeBid(int playerIndex, Contract bid) {
        return performAction(() -> phase.bid(this, playerIndex, bid));
    }

    /** Принимает две карты, которые разыгрывающий хочет снести. */
    public List<GameEvent> discardCards(int playerIndex, List<Card> cards) {
        return performAction(() -> phase.discard(this, playerIndex, cards));
    }

    /** Регистрирует решение защитника: true — вист, false — пас. */
    public List<GameEvent> chooseWhist(int playerIndex, boolean whist) {
        return performAction(() -> phase.chooseWhist(this, playerIndex, whist));
    }

    /** Регистрирует ход картой. Недопустимый ход приводит к исключению. */
    public List<GameEvent> playCard(int playerIndex, Card card) {
        return performAction(() -> phase.playCard(this, playerIndex, card));
    }

    private List<GameEvent> performAction(Runnable action) {
        int firstNewEvent = events.size();
        action.run();
        return Collections.unmodifiableList(new ArrayList<>(events.subList(firstNewEvent, events.size())));
    }

    /** Добавляет событие в журнал модели; метод не выполняет печать. */
    public void addEvent(String type, String message) {
        events.add(new GameEvent(type, message));
    }

    /** Переводит игру после торгов на этап сноса и добавляет прикуп в руку разыгрывающего. */
    public void beginDiscard(int declarer, Contract selectedContract) {
        this.declarerIndex = declarer;
        this.contract = selectedContract;
        for (Card card : talon) {
            players.get(declarer).addCard(card);
        }
        talon.clear();
        phase = new DiscardPhase(declarer);
        currentPlayerIndex = declarer;
        addEvent("CONTRACT", players.get(declarer).getName() + " будет разыгрывать " + selectedContract);
    }

    /** Запускает распасы, если все три участника спасовали в торговле. */
    public void beginRaspasy() {
        this.contract = Contract.raspasy();
        this.declarerIndex = -1;
        addEvent("RASPASY", "Все спасовали — начинаются распасы");
        beginPlaying((dealerIndex + 1) % 3);
    }

    /** Переходит к решениям о висте двух защитников. */
    public void beginWhist(int declarer) {
        phase = new WhistPhase(declarer);
        currentPlayerIndex = (declarer + 1) % 3;
    }

    public void setWhistPlayer(int playerIndex, boolean whist) {
        whistPlayers[playerIndex] = whist;
    }

    /** Начинает розыгрыш с указанного игрока. */
    public void beginPlaying(int firstPlayer) {
        phase = new PlayingPhase();
        currentPlayerIndex = firstPlayer;
        addEvent("PLAY_START", "Начинается розыгрыш. Первый ход: " + players.get(firstPlayer).getName());
    }

    /** Возвращает карты, которыми игрок имеет право сходить в текущей ситуации. */
    public List<Card> getLegalCards(int playerIndex) {
        if (phase == null || phase.getType() != PhaseType.PLAYING) {
            throw new IllegalStateException("Сейчас не идёт розыгрыш");
        }
        List<Card> hand = players.get(playerIndex).getHand();
        if (currentTrick.isEmpty()) {
            return new ArrayList<>(hand);
        }

        Suit leadSuit = currentTrick.get(0).getCard().getSuit();
        List<Card> cardsInLeadSuit = filterBySuit(hand, leadSuit);
        if (!cardsInLeadSuit.isEmpty()) {
            return cardsInLeadSuit;
        }

        if (contract.hasTrump()) {
            List<Card> trumps = filterBySuit(hand, contract.getTrump());
            if (!trumps.isEmpty()) {
                return trumps;
            }
        }
        return new ArrayList<>(hand);
    }

    private List<Card> filterBySuit(List<Card> cards, Suit suit) {
        List<Card> result = new ArrayList<>();
        for (Card card : cards) {
            if (card.getSuit() == suit) {
                result.add(card);
            }
        }
        return result;
    }

    /** Применяет уже проверенный ход и при необходимости закрывает взятку. */
    public void applyCard(int playerIndex, Card card) {
        players.get(playerIndex).removeCard(card);
        currentTrick.add(new PlayedCard(playerIndex, card));
        addEvent("CARD", players.get(playerIndex).getName() + " ходит " + card);

        if (currentTrick.size() < 3) {
            currentPlayerIndex = (playerIndex + 1) % 3;
            return;
        }

        Suit leadSuit = currentTrick.get(0).getCard().getSuit();
        Comparator<Card> comparator = CardComparators.forTrick(leadSuit, contract.getTrump());
        PlayedCard winningPlay = currentTrick.get(0);
        for (int i = 1; i < currentTrick.size(); i++) {
            PlayedCard candidate = currentTrick.get(i);
            if (comparator.compare(candidate.getCard(), winningPlay.getCard()) > 0) {
                winningPlay = candidate;
            }
        }

        int winner = winningPlay.getPlayerIndex();
        players.get(winner).addTrick();
        completedTricks++;
        addEvent("TRICK", "Взятка №" + completedTricks + " достаётся " + players.get(winner).getName());
        currentTrick.clear();

        if (completedTricks == 10) {
            finishDeal();
        } else {
            currentPlayerIndex = winner;
        }
    }

    private void finishDeal() {
        ScoreCalculator.scoreDeal(players, declarerIndex, contract, whistPlayers, whists);
        addEvent("SCORE", createDealScoreMessage());

        boolean allBulletsClosed = true;
        for (Player player : players) {
            if (player.getBullet() < settings.getBulletBarrier()) {
                allBulletsClosed = false;
                break;
            }
        }

        if (allBulletsClosed || dealNumber >= settings.getMaxDeals()) {
            phase = new FinishedPhase();
            String reason = allBulletsClosed ? "все игроки достигли барьера пули" : "достигнут лимит сдач";
            addEvent("PARTY_FINISHED", "Партия завершена: " + reason);
        } else {
            phase = new DealFinishedPhase();
            addEvent("DEAL_FINISHED", "Сдача №" + dealNumber + " завершена");
        }
    }

    private String createDealScoreMessage() {
        StringBuilder text = new StringBuilder("Итоги сдачи: ");
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            if (i > 0) {
                text.append("; ");
            }
            text.append(player.getName())
                    .append(" — взяток: ").append(player.getTricks())
                    .append(", пуля: ").append(player.getBullet())
                    .append(", гора: ").append(player.getMountain());
        }
        return text.toString();
    }

    public Player getPlayer(int playerIndex) {
        return players.get(playerIndex);
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public List<GameEvent> getEvents() {
        return Collections.unmodifiableList(events);
    }

    public List<PlayedCard> getCurrentTrick() {
        return Collections.unmodifiableList(currentTrick);
    }

    public boolean[] getWhistPlayers() {
        return whistPlayers.clone();
    }

    public int[][] getWhists() {
        int[][] copy = new int[3][3];
        for (int i = 0; i < 3; i++) {
            System.arraycopy(whists[i], 0, copy[i], 0, 3);
        }
        return copy;
    }

    public PhaseType getPhaseType() {
        if (phase == null) {
            return null;
        }
        return phase.getType();
    }

    public int getDealNumber() {
        return dealNumber;
    }

    public int getDealerIndex() {
        return dealerIndex;
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    /** Используется объектами фаз для передачи хода следующему игроку. */
    public void setCurrentPlayerIndex(int currentPlayerIndex) {
        this.currentPlayerIndex = currentPlayerIndex;
    }

    public int getDeclarerIndex() {
        return declarerIndex;
    }

    public Contract getContract() {
        return contract;
    }

    public int getCompletedTricks() {
        return completedTricks;
    }

    public int getTalonSize() {
        return talon.size();
    }

    public Contract getHighestBid() {
        if (phase instanceof BiddingPhase) {
            return ((BiddingPhase) phase).getHighestBid();
        }
        return contract;
    }

    public int getHighestBidder() {
        if (phase instanceof BiddingPhase) {
            return ((BiddingPhase) phase).getHighestBidder();
        }
        return declarerIndex;
    }

    public boolean hasPassedInAuction(int playerIndex) {
        if (!(phase instanceof BiddingPhase)) {
            return false;
        }
        return ((BiddingPhase) phase).hasPassed(playerIndex);
    }

    public boolean isFinished() {
        return phase != null && phase.getType() == PhaseType.FINISHED;
    }

    public int[] getFinalResults() {
        return ScoreCalculator.calculateFinalResults(players, whists);
    }

    public GameSettings getSettings() {
        return settings;
    }

    public GameSnapshot getSnapshot() {
        return new GameSnapshot(getPhaseType(), dealNumber, currentPlayerIndex, contract,
                completedTricks, players);
    }
}
