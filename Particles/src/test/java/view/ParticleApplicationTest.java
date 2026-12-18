package view;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named = "javafx.smoke", matches = "true")
class ParticleApplicationTest {
    @Test
    void fullScreenAnimationPausesResumesAndExits() throws Exception {
        Thread application = new Thread(() -> Application.launch(ParticleApplication.class));
        application.setDaemon(true);
        application.start();
        try {
            // Wait for JavaFX startup before submitting work to its event thread.
            boolean ready = false;
            for (int attempt = 0; attempt < 100 && !ready; attempt++) {
                Thread.sleep(100);
                try {
                    ready = onFx(() -> !Window.getWindows().isEmpty());
                } catch (IllegalStateException notStartedYet) {
                    // Platform.runLater is unavailable until toolkit initialization.
                }
            }
            assertTrue(ready, "The application must open a window");
            Stage stage = onFx(() -> (Stage) Window.getWindows().getFirst());
            assertTrue(onFx(stage::isFullScreen));
            Thread.sleep(500);
            onFx(() -> { press(stage, KeyCode.SPACE); return null; });
            WritableImage paused = snapshot(stage);
            Thread.sleep(200);
            assertTrue(samePixels(paused, snapshot(stage)), "Pause must freeze the image");
            onFx(() -> { press(stage, KeyCode.SPACE); return null; });
            Thread.sleep(200);
            assertFalse(samePixels(paused, snapshot(stage)), "Resume must move the particles");
            onFx(() -> { press(stage, KeyCode.ESCAPE); return null; });
            application.join(5000);
            assertFalse(application.isAlive(), "Escape must exit the application");
        } finally {
            Platform.exit();
        }
    }

    private WritableImage snapshot(Stage stage) throws Exception {
        return onFx(() -> {
            StackPane root = (StackPane) stage.getScene().getRoot();
            Canvas canvas = (Canvas) root.getChildren().getFirst();
            return canvas.snapshot(null, null);
        });
    }

    private boolean samePixels(WritableImage first, WritableImage second) {
        if (first.getWidth() != second.getWidth() || first.getHeight() != second.getHeight()) {
            return false;
        }
        for (int y = 0; y < first.getHeight(); y += 2) {
            for (int x = 0; x < first.getWidth(); x += 2) {
                if (first.getPixelReader().getArgb(x, y) != second.getPixelReader().getArgb(x, y)) {
                    return false;
                }
            }
        }
        return true;
    }

    private void press(Stage stage, KeyCode key) {
        stage.getScene().getOnKeyPressed().handle(new KeyEvent(KeyEvent.KEY_PRESSED,
                "", "", key, false, false, false, false));
    }

    private <T> T onFx(Callable<T> action) throws Exception {
        CompletableFuture<T> result = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                result.complete(action.call());
            } catch (Throwable failure) {
                result.completeExceptionally(failure);
            }
        });
        return result.get(10, TimeUnit.SECONDS);
    }
}
