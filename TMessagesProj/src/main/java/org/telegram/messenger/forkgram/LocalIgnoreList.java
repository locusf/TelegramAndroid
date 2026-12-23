package org.telegram.messenger.forkgram;

import java.util.TreeSet;

public final class LocalIgnoreList {
    public static final LocalIgnoreList EMPTY = new LocalIgnoreList(new TreeSet<>());
    private static final long MAX_USER_ID = (1L << 48) - 1;
    private final TreeSet<Long> ids;

    private LocalIgnoreList(TreeSet<Long> ids) {
        this.ids = ids;
    }

    public static LocalIgnoreList parse(String text, long selfId) {
        if (text.trim().isEmpty()) {
            return EMPTY;
        }
        TreeSet<Long> ids = new TreeSet<>();
        for (String part : text.split("[,\\s]+")) {
            if (part.isEmpty()) {
                continue;
            }
            if (!part.matches("[0-9]+")) {
                throw new IllegalArgumentException("Expected a numeric user ID");
            }
            long id = Long.parseLong(part);
            if (id == selfId || id <= 0 || id > MAX_USER_ID) {
                throw new IllegalArgumentException("Invalid user ID");
            }
            ids.add(id);
        }
        if (ids.isEmpty()) {
            throw new IllegalArgumentException("Missing user ID");
        }
        return new LocalIgnoreList(ids);
    }

    public int size() {
        return ids.size();
    }

    public boolean contains(long userId) {
        return userId > 0 && ids.contains(userId);
    }

    public boolean hides(long sender, long directReplySender) {
        return contains(sender) || contains(directReplySender);
    }

    public static final class BadgeCounts {
        private int hiddenUnread;
        private int hiddenMentions;

        public void addHidden(boolean unread, boolean unreadMention) {
            if (unread) hiddenUnread++;
            if (unreadMention) hiddenMentions++;
        }

        public int messages(int total) {
            return Math.max(0, total - hiddenUnread);
        }

        public int mentions(int total) {
            return Math.max(0, total - hiddenMentions);
        }
    }

    public LocalIgnoreList toggled(long userId) {
        if (userId <= 0 || userId > MAX_USER_ID) {
            throw new IllegalArgumentException("Invalid user ID");
        }
        TreeSet<Long> updated = new TreeSet<>(ids);
        if (!updated.remove(userId)) {
            updated.add(userId);
        }
        return new LocalIgnoreList(updated);
    }

    public String serialize() {
        StringBuilder text = new StringBuilder();
        for (long id : ids) {
            if (text.length() != 0) {
                text.append('\n');
            }
            text.append(id);
        }
        return text.toString();
    }
}
