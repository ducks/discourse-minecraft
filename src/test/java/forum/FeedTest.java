package forum;

import static org.junit.jupiter.api.Assertions.*;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

class FeedTest {
    @Test
    void bookHasPlainTextAndOnlyConfiguredLinks() {
        var notice = new Feed.Notice(43, "Trail report", "sam", "<red>Clear skies", 1);
        var page = BoardPlugin.page(notice, "https://forum.example");
        assertEquals("Trail report\nsam · 1 reply\n\n<red>Clear skies\n\nOpen thread",
                PlainTextComponentSerializer.plainText().serialize(page));
        assertEquals(net.kyori.adventure.text.event.ClickEvent.openUrl("https://forum.example/t/43"),
                page.children().getLast().clickEvent());
        assertEquals(2, BoardPlugin.page(notice, "").children().size());
    }

    @Test
    void shortensWithoutSplittingSurrogates() {
        assertEquals("A\uD834\uDD1E…", BoardPlugin.shorten("A\uD834\uDD1EBC", 3));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "FORUM", matches = ".+")
    void readsLiveTopics() throws Exception {
        var notices = new Feed(System.getenv("FORUM"), 0).read();
        assertFalse(notices.isEmpty());
        assertTrue(notices.size() <= 10);
        for (var n : notices) {
            assertTrue(n.id() > 0);
            assertFalse(n.title().isBlank());
            assertNotNull(BoardPlugin.page(n, ""));
        }
        System.out.println("Rendered " + notices.size() + " Discourse notices.");
    }
}
