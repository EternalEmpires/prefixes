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

package net.eternalempires.prefixes.paper.util;

import net.eternalempires.prefixes.paper.PrefixesPaper;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@UtilityClass
public class NametagUtil {

    private static final NamespacedKey NAMESPACED_KEY = NamespacedKey.fromString("prefix", JavaPlugin.getProvidingPlugin(PrefixesPaper.class));

    private static final Map<UUID, TextDisplay> nametags = new HashMap<>();

    static {
        Bukkit.getScheduler().runTaskTimer(JavaPlugin.getProvidingPlugin(PrefixesPaper.class), () -> {
            nametags.forEach((uuid, display) -> {
                final Player player = Bukkit.getPlayer(uuid);

                if (player != null) {
                    display.setBillboard(Display.Billboard.CENTER);
                }
            });
        }, 1, 1);
    }

    public static void fixMount(Player player) {
        if (nametags.containsKey(player.getUniqueId())) {
            final TextDisplay textDisplay = nametags.get(player.getUniqueId());

            if (!player.getPassengers().contains(textDisplay)) {
                player.addPassenger(textDisplay);
            }
        }
    }

    public static void spawnOrUpdate(@NotNull Player player, @NotNull Component component) {
        if (!player.isOnline()) {
            return;
        }

        if (nametags.containsKey(player.getUniqueId())) {
            final TextDisplay textDisplay = nametags.get(player.getUniqueId());

            textDisplay.text(component);
        } else {
            final TextDisplay textDisplay = player.getWorld().spawn(player.getLocation(), TextDisplay.class, prelifeEntity -> {
                final Transformation transformation = prelifeEntity.getTransformation();

                transformation.getTranslation().set(new Vector3f(0, 0.2f, 0));

                prelifeEntity.setTransformation(transformation);

                assert NAMESPACED_KEY != null;

                prelifeEntity.getPersistentDataContainer().set(NAMESPACED_KEY, PersistentDataType.BYTE, (byte) 1);
                prelifeEntity.setBillboard(Display.Billboard.CENTER);
                prelifeEntity.text(component);
                prelifeEntity.setPersistent(false);

                player.addPassenger(prelifeEntity);
            });

            nametags.put(player.getUniqueId(), textDisplay);
        }
    }

    public static void removeOrCleanup(@NotNull Player player) {
        assert NAMESPACED_KEY != null;

        if (nametags.containsKey(player.getUniqueId())) {
            final TextDisplay textDisplay = nametags.get(player.getUniqueId());

            if (textDisplay != null) {
                textDisplay.remove();
            }
        } else {
            player.getPassengers().stream()
                    .filter(TextDisplay.class::isInstance)
                    .filter(display -> display.getPersistentDataContainer().has(NAMESPACED_KEY))
                    .forEach(Entity::remove);
        }

        nametags.remove(player.getUniqueId());
    }
}
