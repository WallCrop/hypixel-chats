package custom.chat.client;

public enum ChatMode {
    NORMAL("Normal", ""),
    PARTY("Party", "/pc "),
    GUILD("Guild", "/gc ");

    private final String displayName;
    private final String prefix;

    ChatMode(String displayName, String prefix) {
        this.displayName = displayName;
        this.prefix = prefix;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getPrefix() {
        return prefix;
    }

    public ChatMode next() {
        return values()[(this.ordinal() + 1) % values().length];
    }
}
