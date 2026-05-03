package com.canyon.tutoring.model;

import static com.google.common.truth.Truth.assertThat;

import com.google.firebase.Timestamp;

import org.junit.Test;

import java.util.Calendar;

public class TransactionModelTest {

    @Test
    public void isCredit_typeCredit_returnsTrue() {
        Transaction transaction = new Transaction();
        transaction.setType("credit");
        assertThat(transaction.isCredit()).isTrue();
    }

    @Test
    public void getFormattedAmount_creditType_hasPlusPrefix() {
        Transaction transaction = new Transaction();
        transaction.setType("credit");
        transaction.setAmount(100.0);
        assertThat(transaction.getFormattedAmount()).startsWith("+");
    }

    @Test
    public void getFormattedAmount_debitType_hasMinusPrefix() {
        Transaction transaction = new Transaction();
        transaction.setType("debit");
        transaction.setAmount(25.0);
        assertThat(transaction.getFormattedAmount()).startsWith("-");
    }

    @Test
    public void getFormattedDate_todayTimestamp_returnsToday() {
        Transaction transaction = new Transaction();
        transaction.setCreatedAt(Timestamp.now());
        assertThat(transaction.getFormattedDate()).isEqualTo("Today");
    }

    @Test
    public void getFormattedDate_yesterdayTimestamp_returnsYesterday() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -1);
        Transaction transaction = new Transaction();
        transaction.setCreatedAt(new Timestamp(calendar.getTime()));
        assertThat(transaction.getFormattedDate()).isEqualTo("Yesterday");
    }
}
