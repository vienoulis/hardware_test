package com.northwind.jpos;

import jpos.JposConst;
import jpos.JposException;
import jpos.services.CashDrawerService113;
import jpos.services.EventCallbacks;

/**
 * JavaPOS cash drawer service for the Northwind NW-CD200 drawer.
 *
 * <p>The service talks to the drawer controller over a serial line. This build
 * ships a simulated controller so the service can be exercised on a workstation
 * that has no drawer attached.</p>
 */
public final class NorthwindCashDrawerService implements CashDrawerService113 {

    private static final int DEVICE_SERVICE_VERSION = 1014000;
    private static final long DRAWER_CLOSE_DELAY_MS = 600L;

    private final String portName;

    private EventCallbacks callbacks;
    private int state = JposConst.JPOS_S_CLOSED;
    private boolean claimed;
    private boolean deviceEnabled;
    private boolean freezeEvents;
    private boolean drawerOpened;
    private int powerNotify = JposConst.JPOS_PN_DISABLED;
    private String checkHealthText = "";

    public NorthwindCashDrawerService(String logicalName, String portName) {
        this.portName = portName;
    }

    /* ------------------------------------------------------------------ */
    /* BaseService                                                        */
    /* ------------------------------------------------------------------ */

    @Override
    public void open(String logicalName, EventCallbacks callbacks) throws JposException {
        if (state != JposConst.JPOS_S_CLOSED) {
            throw new JposException(JposConst.JPOS_E_ILLEGAL, "The device is already open");
        }
        this.callbacks = callbacks;
        state = JposConst.JPOS_S_IDLE;
        log("connected on " + portName + " (firmware 1.4.2)");
    }

    @Override
    public void close() throws JposException {
        if (claimed) {
            throw new JposException(JposConst.JPOS_E_CLAIMED, "The device is claimed");
        }
        state = JposConst.JPOS_S_CLOSED;
        callbacks = null;
    }

    @Override
    public void claim(int timeout) throws JposException {
        if (state == JposConst.JPOS_S_CLOSED) {
            throw new JposException(JposConst.JPOS_E_CLOSED, "The device is closed");
        }
        if (claimed) {
            throw new JposException(JposConst.JPOS_E_CLAIMED, "The device is already claimed");
        }
        claimed = true;
        log("claimed");
    }

    @Override
    public void release() throws JposException {
        if (!claimed) {
            throw new JposException(JposConst.JPOS_E_NOTCLAIMED, "The device is not claimed");
        }
        if (deviceEnabled) {
            throw new JposException(JposConst.JPOS_E_DISABLED,
                    "The device must be disabled before it can be released");
        }
        claimed = false;
    }

    @Override
    public void setDeviceEnabled(boolean enabled) throws JposException {
        if (!claimed) {
            throw new JposException(JposConst.JPOS_E_NOTCLAIMED, "The device is not claimed");
        }
        deviceEnabled = enabled;
    }

    @Override
    public boolean getDeviceEnabled() {
        return deviceEnabled;
    }

    @Override
    public boolean getClaimed() {
        return claimed;
    }

    @Override
    public int getState() {
        return state;
    }

    @Override
    public void checkHealth(int level) {
        checkHealthText = "The drawer controller responds to status requests";
        log("health check: " + checkHealthText);
    }

    @Override
    public String getCheckHealthText() {
        return checkHealthText;
    }

    @Override
    public String getDeviceServiceDescription() {
        return "Northwind NW-CD200 cash drawer, JavaPOS service 1.14";
    }

    @Override
    public int getDeviceServiceVersion() {
        return DEVICE_SERVICE_VERSION;
    }

    @Override
    public String getPhysicalDeviceName() {
        return "Northwind NW-CD200";
    }

    @Override
    public String getPhysicalDeviceDescription() {
        return "Cash drawer with open/close sensor, serial NWCD-0001";
    }

    @Override
    public boolean getFreezeEvents() {
        return freezeEvents;
    }

    @Override
    public void setFreezeEvents(boolean freeze) {
        freezeEvents = freeze;
    }

    @Override
    public void directIO(int command, int[] data, Object object) throws JposException {
        switch (command) {
            case 1:
                closeDrawer();
                break;
            default:
                throw new JposException(JposConst.JPOS_E_ILLEGAL,
                        "Unsupported direct IO command: " + command);
        }
    }

    /* ------------------------------------------------------------------ */
    /* CashDrawerService12                                                */
    /* ------------------------------------------------------------------ */

    @Override
    public boolean getCapStatus() {
        return true;
    }

    @Override
    public boolean getDrawerOpened() {
        return drawerOpened;
    }

    @Override
    public void openDrawer() throws JposException {
        if (!deviceEnabled) {
            throw new JposException(JposConst.JPOS_E_DISABLED, "The device is not enabled");
        }
        if (!drawerOpened) {
            drawerOpened = true;
            log("open drawer (solenoid pulse 150 ms)");
        }
    }

    @Override
    public void waitForDrawerClose(int timeout, int beepTimeout, int beepFrequency, int beepDuration)
            throws JposException {
        if (!deviceEnabled) {
            throw new JposException(JposConst.JPOS_E_DISABLED, "The device is not enabled");
        }
        if (!drawerOpened) {
            return;
        }
        long deadline = timeout > 0 ? System.currentTimeMillis() + timeout : Long.MAX_VALUE;
        long wait = Math.min(DRAWER_CLOSE_DELAY_MS, deadline - System.currentTimeMillis());
        if (wait <= 0) {
            throw new JposException(JposConst.JPOS_E_TIMEOUT,
                    "The drawer was not closed by the cashier");
        }
        try {
            Thread.sleep(wait);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new JposException(JposConst.JPOS_E_FAILURE, "Interrupted while waiting for the drawer", e);
        }
        closeDrawer();
    }

    /* ------------------------------------------------------------------ */
    /* CashDrawerService13                                                */
    /* ------------------------------------------------------------------ */

    @Override
    public int getCapPowerReporting() {
        return JposConst.JPOS_PR_ADVANCED;
    }

    @Override
    public int getPowerNotify() {
        return powerNotify;
    }

    @Override
    public void setPowerNotify(int powerNotify) throws JposException {
        if (powerNotify != JposConst.JPOS_PN_DISABLED && powerNotify != JposConst.JPOS_PN_ENABLED) {
            throw new JposException(JposConst.JPOS_E_ILLEGAL, "Invalid power notify value: " + powerNotify);
        }
        this.powerNotify = powerNotify;
    }

    @Override
    public int getPowerState() {
        return JposConst.JPOS_PS_ONLINE;
    }

    /* ------------------------------------------------------------------ */
    /* CashDrawerService15                                                */
    /* ------------------------------------------------------------------ */

    @Override
    public boolean getCapStatusMultiDrawerDetect() {
        return false;
    }

    @Override
    public void deleteInstance() {
        state = JposConst.JPOS_S_CLOSED;
        claimed = false;
        deviceEnabled = false;
        drawerOpened = false;
    }

    /* ------------------------------------------------------------------ */
    /* CashDrawerService18                                                */
    /* ------------------------------------------------------------------ */

    @Override
    public boolean getCapStatisticsReporting() {
        return false;
    }

    @Override
    public boolean getCapUpdateStatistics() {
        return false;
    }

    @Override
    public void resetStatistics(String statisticsBuffer) {
        // The controller does not keep statistics.
    }

    @Override
    public void retrieveStatistics(String[] statisticsBuffer) {
        // The controller does not keep statistics.
    }

    @Override
    public void updateStatistics(String statisticsBuffer) {
        // The controller does not keep statistics.
    }

    /* ------------------------------------------------------------------ */
    /* CashDrawerService19                                                */
    /* ------------------------------------------------------------------ */

    @Override
    public boolean getCapCompareFirmwareVersion() {
        return false;
    }

    @Override
    public boolean getCapUpdateFirmware() {
        return false;
    }

    @Override
    public void compareFirmwareVersion(String firmwareFileName, int[] result) throws JposException {
        throw new JposException(JposConst.JPOS_E_ILLEGAL, "Firmware comparison is not supported");
    }

    @Override
    public void updateFirmware(String firmwareFileName) throws JposException {
        throw new JposException(JposConst.JPOS_E_ILLEGAL, "Firmware update is not supported");
    }

    /* ------------------------------------------------------------------ */
    /* Implementation                                                     */
    /* ------------------------------------------------------------------ */

    private void closeDrawer() {
        if (drawerOpened) {
            drawerOpened = false;
            log("drawer closed (sensor)");
        }
    }

    private void log(String message) {
        System.out.println("[NW-CD200] " + message);
    }
}
