package com.athar.feature.today

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

class PendingReviewTest {
    @Test fun `existing installment references warrant an amount check before posting`() {
        assertThat(reviewHint("خصم: قسط تمويل 007\nالقسط: 125.25 SAR")).isNotNull()
        assertThat(reviewHint("POS Purchase 7 SAR")).isNull()
    }
    @Test fun `declines and bank notices are not ordinary purchases`() {
        assertThat(reviewHint("تم رفض العملية: شراء")).isEqualTo(ReviewHint.DECLINE)
        assertThat(reviewHint("تم تنفيذ طلبكم رقم 123")).isEqualTo(ReviewHint.NOTICE)
        assertThat(reviewHint("Credit card REFUND")).isEqualTo(ReviewHint.REFUND)
        assertThat(reviewHint("شراء عبر نقاط البيع")).isNull()
        assertThat(reviewHint(null)).isNull()
    }
}
