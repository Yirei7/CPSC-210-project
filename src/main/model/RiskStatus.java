package model;

/**
 * Represents whether a risk is currently active in the register.
 * OPEN risks are considered in the "open risks" list.
 * CLOSED risks are no longer considered active.
*/
public enum RiskStatus {
    OPEN,
    CLOSED
}
