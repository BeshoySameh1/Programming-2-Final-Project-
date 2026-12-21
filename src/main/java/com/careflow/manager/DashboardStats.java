package com.careflow.manager;

public class DashboardStats {
    private final int totalPatients, appointmentsToday, waitingNow, completedToday, cancelledToday, noShowToday;
    private final int lowStockCount, unpaidInvoices;
    private final double revenueToday, outstandingBalance;

    public DashboardStats(int totalPatients, int appointmentsToday, int waitingNow, int completedToday,
                          int cancelledToday, int noShowToday, double revenueToday, int lowStockCount,
                          int unpaidInvoices, double outstandingBalance) {
        this.totalPatients = totalPatients;
        this.appointmentsToday = appointmentsToday;
        this.waitingNow = waitingNow;
        this.completedToday = completedToday;
        this.cancelledToday = cancelledToday;
        this.noShowToday = noShowToday;
        this.revenueToday = revenueToday;
        this.lowStockCount = lowStockCount;
        this.unpaidInvoices = unpaidInvoices;
        this.outstandingBalance = outstandingBalance;
    }

    public int getTotalPatients() { return totalPatients; }
    public int getAppointmentsToday() { return appointmentsToday; }
    public int getWaitingNow() { return waitingNow; }
    public int getCompletedToday() { return completedToday; }
    public int getCancelledToday() { return cancelledToday; }
    public int getNoShowToday() { return noShowToday; }
    public double getRevenueToday() { return revenueToday; }
    public int getLowStockCount() { return lowStockCount; }
    public int getUnpaidInvoices() { return unpaidInvoices; }
    public double getOutstandingBalance() { return outstandingBalance; }
}
