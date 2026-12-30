package com.happyappstudio.vntax.core.business

enum class BusinessCase {

    /** Đến mức doanh thu không phải nộp thuế (1 tỷ đồng/năm). */
    EXEMPT,
    UP_TO_3B,
    FROM_3B_TO_50B,
    ABOVE_50B
}
