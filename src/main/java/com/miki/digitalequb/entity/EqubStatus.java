package com.miki.digitalequb.entity;

public enum EqubStatus {
    PENDING,   // ገና የተፈጠረ (በአድሚን አልተፈቀደም)
    OPEN,      // በአድሚን የተፈቀደ (ሰዎች መግባት ይችላሉ)
    ACTIVE,    // እቁቡ ተጀምሯል (እጣ እየወጣ ነው)
    COMPLETED  // እቁቡ አልቋል
}