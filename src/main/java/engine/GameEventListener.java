package engine;
/**
 * Callback interface decoupling {@link GameEngine} events from UI and audio playback.
 */

public interface GameEventListener {
    void onSoundEffect(String soundKey);
}
