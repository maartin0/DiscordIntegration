package de.erdbeerbaerlp.dcintegration.common.discordCommands;

import de.erdbeerbaerlp.dcintegration.common.storage.Configuration;
import de.erdbeerbaerlp.dcintegration.common.storage.Localization;
import de.erdbeerbaerlp.dcintegration.common.storage.linking.LinkManager;
import de.erdbeerbaerlp.dcintegration.common.storage.linking.PlayerLink;
import de.erdbeerbaerlp.dcintegration.common.util.MessageUtils;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.InteractionHook;
import net.dv8tion.jda.api.requests.restaction.interactions.ReplyCallbackAction;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Removes the link of the user running the command.
 */
public class CommandUnlink extends DiscordCommand {

    public CommandUnlink() {
        super("unlink", Localization.instance().commands.descriptions.unlink);
    }

    @Override
    public void execute(SlashCommandInteractionEvent ev, ReplyCallbackAction replyCallbackAction) {
        final CompletableFuture<InteractionHook> reply = replyCallbackAction.setEphemeral(true).submit();
        final String discordID = ev.getUser().getId();
        final PlayerLink link = LinkManager.isDiscordUserLinked(discordID) ? LinkManager.getLink(discordID, null) : null;
        if (link == null) {
            reply.thenAccept((c) -> c.editOriginal(Localization.instance().linking.notLinked.replace("%method%", Configuration.instance().linking.whitelistMode ? (Localization.instance().linking.linkMethodWhitelistCode.replace("%prefix%", "/")) : Localization.instance().linking.linkMethodIngame)).queue());
            return;
        }
        final String playerName = getPlayerName(link);
        if (LinkManager.unlinkPlayer(discordID)) {
            LinkManager.save();
            reply.thenAccept((c) -> c.editOriginal(Localization.instance().linking.unlinkSuccessful.replace("%player%", playerName)).queue());
        } else {
            reply.thenAccept((c) -> c.editOriginal(Localization.instance().linking.unlinkFailed).queue());
        }
    }

    private static String getPlayerName(final PlayerLink link) {
        final String uuid = (link.mcPlayerUUID != null && !link.mcPlayerUUID.isEmpty()) ? link.mcPlayerUUID : link.floodgateUUID;
        try {
            final String name = MessageUtils.getNameFromUUID(UUID.fromString(uuid));
            return name != null ? name : uuid;
        } catch (IllegalArgumentException | NullPointerException e) {
            return String.valueOf(uuid);
        }
    }

    @Override
    public boolean canUserExecuteCommand(@NotNull User user) {
        return true;
    }
}
