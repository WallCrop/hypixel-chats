package custom.chat.client;

public class ChatModeManager {
    private static ChatMode currentMode = ChatMode.NORMAL;

    public static ChatMode getCurrentMode() {
        return currentMode;
    }

    public static void setMode(ChatMode mode) {
        currentMode = mode;
    }

    public static String applyPrefix(String message) {
        // Don't add prefix if message already starts with a command
        if (message.startsWith("/")) {
            return message;
        }
        return currentMode.getPrefix() + message;
    }
}
