package com.pennywiseai.tracker.receiver

import com.pennywiseai.tracker.data.database.entity.TransactionType
import com.pennywiseai.tracker.receiver.SmsBroadcastReceiver.AlertSlot
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Which action fills a transaction alert's one free slot. Note always takes the
 * third slot and the picker the second, so this is the whole layout question.
 */
class SmsBroadcastReceiverAlertLayoutTest {
    private fun layout(type: TransactionType, uncategorized: Boolean, excluded: Boolean = false, bill: Boolean = false) =
        SmsBroadcastReceiver.alertLayout(type, uncategorized, excluded, bill)

    private fun inTrip(type: TransactionType, uncategorized: Boolean, excluded: Boolean = false, bill: Boolean = false) =
        SmsBroadcastReceiver.alertLayout(type, uncategorized, excluded, bill, tripAction = true)

    @Test
    fun `spending and income get Not an expense, sorted or not`() {
        listOf(TransactionType.EXPENSE, TransactionType.CREDIT, TransactionType.INCOME).forEach {
            assertEquals(it.name, AlertSlot.EXCLUDE, layout(it, uncategorized = true))
            assertEquals(it.name, AlertSlot.EXCLUDE, layout(it, uncategorized = false))
        }
    }

    @Test
    fun `a bill's Track or Update price replaces Not an expense`() {
        assertEquals(AlertSlot.BILL, layout(TransactionType.EXPENSE, uncategorized = true, bill = true))
        assertEquals(AlertSlot.BILL, layout(TransactionType.EXPENSE, uncategorized = false, bill = true))
    }

    @Test
    fun `transfers and investments never offer exclusion, so an unsorted one keeps a quick pick`() {
        listOf(TransactionType.TRANSFER, TransactionType.INVESTMENT).forEach {
            assertEquals(it.name, AlertSlot.QUICK_PICK, layout(it, uncategorized = true))
            assertEquals(it.name, AlertSlot.NONE, layout(it, uncategorized = false))
        }
    }

    @Test
    fun `an already-excluded transaction gets no exclusion button`() {
        assertEquals(AlertSlot.QUICK_PICK, layout(TransactionType.EXPENSE, uncategorized = true, excluded = true))
        assertEquals(AlertSlot.NONE, layout(TransactionType.EXPENSE, uncategorized = false, excluded = true))
    }

    @Test
    fun `a sorted row with nothing to offer leaves the alert at two actions`() {
        assertEquals(AlertSlot.NONE, layout(TransactionType.TRANSFER, uncategorized = false))
        assertEquals(AlertSlot.NONE, layout(TransactionType.EXPENSE, uncategorized = false, excluded = true))
    }

    @Test
    fun `Remove from trip outranks every other claim on the slot`() {
        // over Not an expense
        assertEquals(AlertSlot.TRIP, inTrip(TransactionType.EXPENSE, uncategorized = false))
        assertEquals(AlertSlot.TRIP, inTrip(TransactionType.EXPENSE, uncategorized = true))
        // over a bill offer: a missed one is still listed under "Suggested", leaving a trip is not
        assertEquals(AlertSlot.TRIP, inTrip(TransactionType.EXPENSE, uncategorized = true, bill = true))
        assertEquals(AlertSlot.TRIP, inTrip(TransactionType.CREDIT, uncategorized = false, bill = true))
        // over a quick pick on a row that is already excluded
        assertEquals(AlertSlot.TRIP, inTrip(TransactionType.EXPENSE, uncategorized = true, excluded = true))
    }

    @Test
    fun `quick picks only fill the slot nothing else wants`() {
        // every other claim beaten: unsorted, not excludable, no bill, no trip
        assertEquals(AlertSlot.QUICK_PICK, layout(TransactionType.INVESTMENT, uncategorized = true))
        // a bill offer takes it back
        assertEquals(AlertSlot.BILL, layout(TransactionType.INVESTMENT, uncategorized = true, bill = true))
    }
}
