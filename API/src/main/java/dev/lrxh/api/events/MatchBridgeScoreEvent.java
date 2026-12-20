package dev.lrxh.api.events;

import dev.lrxh.api.match.IMatch;
import dev.lrxh.api.match.participant.IParticipant;
import lombok.Getter;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
public class MatchBridgeScoreEvent extends Event {
    private static final HandlerList handlers = new HandlerList();
    private final IMatch match;
    private final IParticipant scorer;
    private final int redPoints;
    private final int bluePoints;

    public MatchBridgeScoreEvent(IMatch match, IParticipant scorer, int redPoints, int bluePoints) {
        this.match = match;
        this.scorer = scorer;
        this.redPoints = redPoints;
        this.bluePoints = bluePoints;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }
}
