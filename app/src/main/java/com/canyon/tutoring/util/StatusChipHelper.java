/*
 * StatusChipHelper.java
 *
 * Purpose: Applies consistent status chip colors and labels for session states
 * Layer:   Util
 * Pattern: Utility
 *
 * User Stories: US-05, US-06, US-11
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.util;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.canyon.tutoring.R;

/**
 * Helper for applying visual styling and label text to status chips.
 */
public final class StatusChipHelper {

    /**
     * Creates a new StatusChipHelper instance.
     */
    private StatusChipHelper() {
        // Utility class
    }

    /**
     * Applies style and label to a status chip.
     *
     * @param chipContainer chip background view
     * @param dotView optional status dot view
     * @param labelView status label text
     * @param status status key
     */
    public static void applyStatus(@NonNull View chipContainer,
                                   TextView dotView,
                                   @NonNull TextView labelView,
                                   String status) {
        int bgColor;
        int textColor;
        int dotColor;
        int labelRes;

        switch (status != null ? status : "") {
            case "pending":
                bgColor = R.color.colorWarningContainer;
                textColor = R.color.colorStatusPendingText;
                dotColor = R.color.colorWarning;
                labelRes = R.string.session_pending;
                break;
            case "confirmed":
                bgColor = R.color.colorSuccessContainer;
                textColor = R.color.colorStatusConfirmedText;
                dotColor = R.color.colorSuccess;
                labelRes = R.string.session_confirmed;
                break;
            case "completed":
                bgColor = R.color.colorStatusCompletedBg;
                textColor = R.color.colorStatusCompletedText;
                dotColor = R.color.colorDisabledText;
                labelRes = R.string.session_completed;
                break;
            case "cancelled":
                bgColor = R.color.colorErrorContainer;
                textColor = R.color.colorStatusCancelledText;
                dotColor = R.color.colorError;
                labelRes = R.string.session_cancelled;
                break;
            case "payment_required":
                bgColor = R.color.colorInfoBg;
                textColor = R.color.colorInfo;
                dotColor = R.color.colorStatusUpcomingDot;
                labelRes = R.string.payment_required;
                break;
            default:
                bgColor = R.color.colorStatusCompletedBg;
                textColor = R.color.colorTextSecondary;
                dotColor = R.color.colorDisabledText;
                labelRes = 0;
                break;
        }

        if (chipContainer.getBackground() != null) {
            chipContainer.getBackground().setTint(
                    ContextCompat.getColor(chipContainer.getContext(), bgColor));
        }
        if (dotView != null && dotView.getBackground() != null) {
            dotView.getBackground().setTint(
                    ContextCompat.getColor(chipContainer.getContext(), dotColor));
        }
        labelView.setTextColor(ContextCompat.getColor(chipContainer.getContext(), textColor));
        if (labelRes != 0) {
            labelView.setText(labelRes);
        } else {
            labelView.setText(status != null ? status : "Unknown");
        }
    }
}
