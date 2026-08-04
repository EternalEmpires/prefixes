/*
 * ETERNAL EMPIRES SOURCE-AVAILABLE LICENSE v1.0
 *
 * Copyright (c) 2026 Jonas Schnell, holder of the "Eternal Empires" trademark.
 * All rights reserved.
 *
 * "Software" means the code, assets, and documentation in this repository.
 * "Contribution" means anything You submit to this or a related Eternal
 * Empires repository. "Official Project" means the Eternal Empires
 * Minecraft server and anything it or its trademark holder officially
 * operates or authorizes in writing.
 *
 * You may view, use, copy, and modify the Software only for private,
 * non-commercial purposes on closed test/development systems not accessible
 * to the public. Any other use, including public servers, commercial use,
 * paid or ad-monetized services, or running a Minecraft server other than
 * the Official Project, is not permitted. Commercial use is reserved
 * exclusively for the Official Project.
 *
 * By submitting a Contribution, You grant the trademark holder an exclusive,
 * worldwide, perpetual, irrevocable, transferable, and sub-licensable right
 * to use, modify, distribute, and commercially exploit the Contribution, to
 * the fullest extent permitted by law, and confirm You hold the rights to
 * grant this. The Contribution becomes part of the Software and is governed
 * by these same terms; no part of the Software may be used, extracted, or
 * licensed on different terms merely because it originates from a
 * Contribution rather than from the trademark holder.
 *
 * "Eternal Empires" and its branding remain the trademark holder's property;
 * this license grants no right to use them beyond describing the Software's
 * origin.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND. TO THE
 * MAXIMUM EXTENT PERMITTED BY LAW, THE TRADEMARK HOLDER AND CONTRIBUTORS
 * ARE NOT LIABLE FOR DAMAGES ARISING FROM THE SOFTWARE, EXCEPT WHERE CAUSED
 * BY INTENT, GROSS NEGLIGENCE, OR RESULTING IN PERSONAL INJURY.
 *
 * This license terminates automatically upon breach; You must then stop
 * using the Software and destroy all copies. Governed by German law,
 * excluding conflict-of-law rules.
 */

package net.eternalempires.prefixes.paper.listener;

import com.google.common.eventbus.Subscribe;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import net.eternalempires.permissions.api.PermissionsAPI;
import net.eternalempires.permissions.api.event.PermissionPlayerUpdateEvent;
import net.eternalempires.permissions.api.player.PermissionPlayer;
import net.eternalempires.permissions.api.player.PermissionPlayerProvider;
import net.eternalempires.permissions.api.role.PermissionRole;
import net.eternalempires.permissions.api.role.PermissionRoleProvider;
import net.eternalempires.permissions.api.role.meta.PermissionRoleMetadata;
import net.eternalempires.prefixes.paper.config.FormatsConfig;
import net.eternalempires.prefixes.paper.util.NametagUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

@Singleton
public class PlayerListListener implements Listener {

    private final FormatsConfig formatsConfig;

    private final Scoreboard scoreboard;

    @Inject
    public PlayerListListener(FormatsConfig config) {
        this.formatsConfig = config;

        this.scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();

        scoreboard.getTeams().forEach(Team::unregister);

        PermissionRoleProvider.getInstance().listRoles().forEach(role -> {
            final int weight = role.getWeight();

            final String adaptedNulls = "0".repeat(weight > 9 ? 0 : 1);

            final Team team = scoreboard.registerNewTeam(adaptedNulls + weight);

            team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
        });

        PermissionsAPI.getEventBus().register(this);
    }

    @Subscribe
    public void userLoadEvent(PermissionPlayerUpdateEvent event) {
        final Player player = Bukkit.getPlayer(event.getPlayer().getUniqueId());

        if (player == null) {
            return;
        }

        refreshPlayer(player);

        NametagUtil.spawnOrUpdate(player, buildComponent(player, formatsConfig));
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        refreshPlayer(event.getPlayer());

        NametagUtil.spawnOrUpdate(event.getPlayer(), buildComponent(event.getPlayer(), formatsConfig));
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        NametagUtil.removeOrCleanup(event.getPlayer());
    }

    public void refreshPlayer(Player player) {
        player.setScoreboard(scoreboard);

        player.playerListName(buildComponent(player, formatsConfig));

        scoreboard.getTeams().stream().filter(team -> team.hasPlayer(player)).forEach(team -> {
            team.removePlayer(player);
        });

        final PermissionRole role = PermissionPlayerProvider.getInstance().getPlayerByUniqueId(player.getUniqueId()).getRole();

        final int weight = role.getWeight();

        final String adaptedNulls = "0".repeat(weight > 9 ? 0 : 1);

        scoreboard.getTeam(adaptedNulls + weight).addPlayer(player);
    }

    public static Component buildComponent(Player player, FormatsConfig formatsConfig) {
        final PermissionPlayer permissionPlayer = PermissionPlayerProvider.getInstance().getPlayerByUniqueId(player.getUniqueId());

        final PermissionRoleMetadata roleMetadata = permissionPlayer.getRole().getMetadata();

        final String prefix = roleMetadata.getMetadata("prefix") != null ? roleMetadata.getMetadata("prefix") : "";
        final String color = roleMetadata.getMetadata("color") != null ? roleMetadata.getMetadata("color") : "#FFFFFF";

        assert prefix != null;
        assert color != null;

        return Component.text(formatsConfig.getPlayerListFormat())
                .replaceText("{prefix}", Component.text(prefix).color(NamedTextColor.WHITE))
                .replaceText("{player}", Component.text(player.getName()).color(TextColor.fromHexString(color)));
    }
}
