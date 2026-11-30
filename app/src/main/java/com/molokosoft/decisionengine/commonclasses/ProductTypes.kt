package com.molokosoft.decisionengine.commonclasses
enum class ProductTypes(val value: String, val productType: String) {
    Weekly("decisionengine_weekly_subscription", "subs"),
    Yearly("yearly_subscription", "subs"),
    FreeTrial("decisionengine_weekly_subscription", "subs"),

    Usages5("decisionengine_pack_5", "inapp"),
    Usages15("decisionengine_pack_15", "inapp"),
    Usages50("decisionengine_pack_50", "inapp"),
    Undefined("", "")
}
