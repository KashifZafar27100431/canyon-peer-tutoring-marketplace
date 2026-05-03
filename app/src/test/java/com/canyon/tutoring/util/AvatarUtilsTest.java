package com.canyon.tutoring.util;

import static com.google.common.truth.Truth.assertThat;

import org.junit.Test;

public class AvatarUtilsTest {

    @Test
    public void getAvatarColor_nullName_returnsDefaultColor() {
        int color = AvatarUtils.getAvatarColor(null);
        assertThat(color).isEqualTo(AvatarUtils.getAvatarColor(""));
    }

    @Test
    public void getAvatarColor_emptyName_returnsDefaultColor() {
        int color = AvatarUtils.getAvatarColor("");
        assertThat(color).isEqualTo(AvatarUtils.getAvatarColor(null));
    }

    @Test
    public void getAvatarColor_sameName_returnsSameColorEveryTime() {
        int first = AvatarUtils.getAvatarColor("Alice");
        int second = AvatarUtils.getAvatarColor("Alice");
        assertThat(first).isEqualTo(second);
    }

    @Test
    public void getInitials_bothNamesPresent_returnsTwoLetterInitials() {
        assertThat(AvatarUtils.getInitials("John", "Doe")).isEqualTo("JD");
    }

    @Test
    public void getInitials_firstNameOnly_returnsOneLetterInitial() {
        assertThat(AvatarUtils.getInitials("John", "")).isEqualTo("J");
    }

    @Test
    public void getInitialsFromFullName_twoWords_returnsFirstLetterOfEach() {
        assertThat(AvatarUtils.getInitialsFromFullName("Jane Smith")).isEqualTo("JS");
    }

    @Test
    public void getInitialsFromFullName_null_returnsQuestionMark() {
        assertThat(AvatarUtils.getInitialsFromFullName(null)).isEqualTo("?");
    }
}
