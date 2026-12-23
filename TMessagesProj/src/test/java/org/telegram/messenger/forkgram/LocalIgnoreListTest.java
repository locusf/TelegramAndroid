package org.telegram.messenger.forkgram;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LocalIgnoreListTest {
    @Test
    public void onlyTheConfiguredProductionAccountIsAllowed() {
        String owner = "634331fd5b9324e0bf9d06ca544d13409c5611be79579b7382d6d519e83f2941";
        assertTrue(QuietChatOwner.allows(5000000001L, false, owner));
        assertFalse(QuietChatOwner.allows(5000000001L, true, owner));
        assertFalse(QuietChatOwner.allows(705032705L, false, owner));
        assertFalse(QuietChatOwner.allows(0, false, owner));
        assertFalse(QuietChatOwner.allows(5000000001L, false, ""));
    }

    @Test
    public void editorRoundTripsLargeIdsWithoutDuplicates() {
        LocalIgnoreList list = LocalIgnoreList.parse(" 42,5000000001\n0042\t17 ", 9);
        assertEquals("17\n42\n5000000001", list.serialize());
        assertTrue(LocalIgnoreList.parse(list.serialize(), 9).contains(5000000001L));
        assertEquals(0, LocalIgnoreList.parse(" \n ", 9).size());
    }

    @Test
    public void rejectsInvalidListsAndOwnAccount() {
        for (String invalid : new String[]{"1,0", "-42", "+42", "1 @name", "1,9", ",,",
                "281474976710656", "18446744073709551616"}) {
            assertThrows(IllegalArgumentException.class, () -> LocalIgnoreList.parse(invalid, 9));
        }
    }

    @Test
    public void onlyTheSenderAndDirectReplyTargetMatch() {
        LocalIgnoreList list = LocalIgnoreList.EMPTY.toggled(42);
        assertTrue(list.hides(42, 0));
        assertFalse(list.hides(88, 0));
        assertTrue(list.hides(88, 42));
        assertFalse(list.hides(99, 88));
        assertFalse(list.hides(-42, -42));
    }

    @Test
    public void togglingRestoresRepliesWithoutChangingOtherAccounts() {
        LocalIgnoreList first = LocalIgnoreList.EMPTY.toggled(42);
        LocalIgnoreList second = LocalIgnoreList.EMPTY.toggled(88);
        LocalIgnoreList restored = first.toggled(42);
        assertFalse(restored.hides(99, 42));
        assertTrue(first.hides(99, 42));
        assertFalse(second.hides(99, 42));
        assertTrue(second.hides(99, 88));
    }
}
