package org.example.carservice.selection.model;

import java.math.BigDecimal;

/**
 * Состояние узла для бинарной/механической диагностики (без измерения износа в процентах).
 */
public enum DefectCondition {

    OK("Исправен (люфтов, стука и течей нет)", new BigDecimal("0.00"), "Норма"),
    MINOR_DEFECT("Начальный дефект (небольшой люфт / надрыв пыльника)", new BigDecimal("65.00"), "Плановая"),
    BROKEN("Сломан (стук, критический люфт, трещина, течь или обрыв)", new BigDecimal("100.00"), "Критическая");

    private final String label;
    private final BigDecimal wearEquivalent;
    private final String urgency;

    DefectCondition(String label, BigDecimal wearEquivalent, String urgency) {
        this.label = label;
        this.wearEquivalent = wearEquivalent;
        this.urgency = urgency;
    }

    /** @return понятное описание состояния для выпадающего списка */
    public String getLabel() {
        return label;
    }

    /** @return числовой эквивалент для хранения в {@code inspection_parts.measured_wear_pct} */
    public BigDecimal getWearEquivalent() {
        return wearEquivalent;
    }

    /** @return соответствующая срочность замены */
    public String getUrgency() {
        return urgency;
    }

    /**
     * Восстанавливает состояние узла по сохранённому в БД проценту при открытии формы редактирования.
     *
     * @param storedWearPct сохранённое значение в БД
     * @return ближайшая категория состояния
     */
    public static DefectCondition fromStoredWear(BigDecimal storedWearPct) {
        if (storedWearPct == null || storedWearPct.compareTo(new BigDecimal("40.00")) < 0) {
            return OK;
        }
        if (storedWearPct.compareTo(new BigDecimal("80.00")) < 0) {
            return MINOR_DEFECT;
        }
        return BROKEN;
    }
}
