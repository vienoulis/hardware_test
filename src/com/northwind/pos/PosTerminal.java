package com.northwind.pos;

import java.util.Locale;

import jpos.CashDrawer;
import jpos.JposException;

/**
 * Console demonstration of the Northwind POS terminal.
 *
 * <p>A sale is registered, the cash drawer is opened and the terminal waits
 * until the drawer has been closed again.</p>
 */
public final class PosTerminal {

    private static final String DRAWER = "CashDrawer";
    private static final int CLAIM_TIMEOUT_MS = 2_000;
    private static final int DRAWER_CLOSE_TIMEOUT_MS = 5_000;
    private static final double VAT_RATE = 0.10;

    private PosTerminal() {
    }

    public static void main(String[] args) {
        System.out.println("Northwind POS terminal 1.4.0");
        System.out.println();

        CashDrawer drawer = new CashDrawer();
        int exitCode = 0;
        try {
            drawer.open(DRAWER);
            drawer.claim(CLAIM_TIMEOUT_MS);
            drawer.setDeviceEnabled(true);
            try {
                exitCode = runSale(drawer);
            } finally {
                shutDown(drawer);
            }
        } catch (JposException e) {
            System.err.println("The cash drawer is not available: " + e.getMessage());
            e.printStackTrace();
            exitCode = 2;
        }

        if (exitCode == 0) {
            System.out.println();
            System.out.println("Shift closed.");
        }
        System.exit(exitCode);
    }

    private static int runSale(CashDrawer drawer) throws JposException {
        double espresso = 2 * 295.00;
        double paperCups = 120.00;
        double subtotal = espresso + paperCups;
        double total = subtotal * (1 + VAT_RATE);
        double vat = total - subtotal;
        double cash = 781.00;

        System.out.println("Sale 1042");
        System.out.printf(Locale.ROOT, "  2 x Espresso beans, 250 g  %8.2f%n", espresso);
        System.out.printf(Locale.ROOT, "  1 x Paper cups, 200 ml     %8.2f%n", paperCups);
        System.out.println("  --------------------------------------");
        System.out.printf(Locale.ROOT, "  Subtotal                   %8.2f%n", subtotal);
        System.out.printf(Locale.ROOT, "  VAT 10%%                    %8.2f%n", vat);
        System.out.printf(Locale.ROOT, "  Total                      %8.2f%n", total);
        System.out.printf(Locale.ROOT, "  Cash                       %8.2f%n", cash);
        System.out.println();

        if (cash < total) {
            System.err.printf(Locale.ROOT, "Insufficient payment: cash %.2f, total %.2f%n", cash, total);
            return 3;
        }

        double change = cash - total;
        System.out.printf(Locale.ROOT, "  Change                     %8.2f%n", change);
        System.out.println();
        System.out.println("Opening the cash drawer");
        drawer.openDrawer();
        System.out.println("Drawer open: " + drawer.getDrawerOpened());

        drawer.waitForDrawerClose(DRAWER_CLOSE_TIMEOUT_MS, 0, 0, 0);
        System.out.println("Drawer open: " + drawer.getDrawerOpened());
        return 0;
    }

    private static void shutDown(CashDrawer drawer) {
        try {
            drawer.setDeviceEnabled(false);
            drawer.release();
        } catch (JposException e) {
            System.err.println("Could not release the cash drawer: " + e.getMessage());
        }
        try {
            drawer.close();
        } catch (JposException e) {
            System.err.println("Could not close the cash drawer: " + e.getMessage());
        }
    }
}
