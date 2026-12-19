package forum;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import net.kyori.adventure.inventory.Book;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

public final class BoardPlugin extends JavaPlugin implements Listener {
    private final AtomicBoolean loading = new AtomicBoolean();
    private volatile List<Feed.Notice> notices = List.of();
    private String publicUrl;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        var feed = new Feed(getConfig().getString("forum"), getConfig().getInt("category"));
        publicUrl = getConfig().getString("public-url", "").replaceFirst("/+$", "");
        getCommand("forum").setExecutor((sender, command, label, args) -> {
            if (sender instanceof Player player) open(player);
            else sender.sendMessage("Discourse notices loaded: " + notices.size());
            return true;
        });
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimerAsynchronously(this, () -> {
            if (!loading.compareAndSet(false, true)) return;
            try {
                notices = feed.read();
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } catch (Exception failure) {
                notices = List.of();
                getLogger().log(Level.WARNING, "Cannot refresh Discourse notices", failure);
            } finally {
                loading.set(false);
            }
        }, 1L, 600L);
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || !(event.getClickedBlock().getState() instanceof Sign sign)
                || !event.getPlayer().hasPermission("discourse.read")) return;
        var line = sign.getTargetSide(event.getPlayer()).line(0);
        if (!PlainTextComponentSerializer.plainText().serialize(line).trim().equalsIgnoreCase("[Forum]")) return;
        event.setCancelled(true);
        open(event.getPlayer());
    }

    private void open(Player player) {
        var current = notices;
        if (current.isEmpty()) {
            player.sendMessage("No public notices available yet.");
            return;
        }
        var pages = current.stream().map(n -> page(n, publicUrl)).toList();
        player.openBook(Book.book(Component.text("Town Notices"), Component.text("Discourse"), pages));
    }

    static Component page(Feed.Notice n, String publicUrl) {
        var page = Component.text(shorten(n.title(), 36), NamedTextColor.DARK_BLUE);
        page = page.append(Component.text("\n" + shorten(n.author(), 16) + " · " + n.replies()
                + (n.replies() == 1 ? " reply" : " replies") + "\n\n", NamedTextColor.DARK_GRAY))
                .append(Component.text(shorten(n.excerpt(), 60), NamedTextColor.BLACK));
        if (!publicUrl.isBlank()) {
            page = page.append(Component.text("\n\nOpen thread", NamedTextColor.DARK_RED, TextDecoration.UNDERLINED)
                    .clickEvent(ClickEvent.openUrl(publicUrl + "/t/" + n.id())));
        }
        return page;
    }

    static String shorten(String raw, int limit) {
        var text = raw.replaceAll("\\s+", " ").strip();
        return text.codePointCount(0, text.length()) <= limit ? text
                : text.substring(0, text.offsetByCodePoints(0, limit - 1)) + "…";
    }
}
