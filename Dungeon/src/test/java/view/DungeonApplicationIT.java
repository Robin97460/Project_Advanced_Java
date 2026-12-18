package view;

import javafx.application.Platform;
import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/** Optional integration test: requires a graphical desktop, unlike GameTest. */
class DungeonApplicationIT {
    @Test
    void windowRendersAndRespondsToKeyboard() throws Exception {
        CompletableFuture<Void> completed = new CompletableFuture<>();
        Platform.startup(() -> {
            Stage stage = new Stage();
            try {
                new DungeonApplication().start(stage);
                assertTrue(stage.isShowing());
                assertTrue(stage.isFullScreen());
                stage.getScene().getRoot().applyCss();
                stage.getScene().getRoot().layout();
                WritableImage initial = stage.getScene().snapshot(null);
                saveScreenshot(initial);
                press(stage.getScene(), KeyCode.RIGHT);
                assertFalse(samePixels(initial, stage.getScene().snapshot(null)),
                        "Moving must update the rendered scene");
                press(stage.getScene(), KeyCode.R);
                assertTrue(samePixels(initial, stage.getScene().snapshot(null)),
                        "Restart must restore the initial scene");
                press(stage.getScene(), KeyCode.SPACE);
                assertFalse(samePixels(initial, stage.getScene().snapshot(null)),
                        "Waiting must update the rendered turn");
                press(stage.getScene(), KeyCode.ESCAPE);
                assertFalse(stage.isShowing());
                completed.complete(null);
            } catch (Throwable failure) {
                completed.completeExceptionally(failure);
            } finally {
                stage.close();
            }
        });
        try {
            completed.get(30, TimeUnit.SECONDS);
        } finally {
            Platform.exit();
        }
    }

    private void press(Scene scene, KeyCode code) {
        Event.fireEvent(scene, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code,
                false, false, false, false));
    }

    private boolean samePixels(WritableImage first, WritableImage second) {
        if (first.getWidth() != second.getWidth() || first.getHeight() != second.getHeight()) return false;
        for (int y = 0; y < (int) first.getHeight(); y++) {
            for (int x = 0; x < (int) first.getWidth(); x++) {
                if (first.getPixelReader().getArgb(x, y) != second.getPixelReader().getArgb(x, y)) return false;
            }
        }
        return true;
    }

    private void saveScreenshot(WritableImage image) throws Exception {
        BufferedImage screenshot = new BufferedImage((int) image.getWidth(), (int) image.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < screenshot.getHeight(); y++) {
            for (int x = 0; x < screenshot.getWidth(); x++) {
                screenshot.setRGB(x, y, image.getPixelReader().getArgb(x, y));
            }
        }
        ImageIO.write(screenshot, "png", Path.of("target", "javafx-smoke.png").toFile());
    }
}
