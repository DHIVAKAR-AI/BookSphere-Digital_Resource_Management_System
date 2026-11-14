package com.librarium.dto;

public class DashboardStatsDTO {

    private long totalTitles;
    private int totalAvailableCopies;
    private int totalIssuedCopies;
    private int totalDamagedLostCopies;
    private int totalCopies;

    public DashboardStatsDTO() {
    }

    public DashboardStatsDTO(long totalTitles, int totalAvailableCopies, int totalIssuedCopies,
                             int totalDamagedLostCopies, int totalCopies) {
        this.totalTitles = totalTitles;
        this.totalAvailableCopies = totalAvailableCopies;
        this.totalIssuedCopies = totalIssuedCopies;
        this.totalDamagedLostCopies = totalDamagedLostCopies;
        this.totalCopies = totalCopies;
    }

    public long getTotalTitles() {
        return totalTitles;
    }

    public void setTotalTitles(long totalTitles) {
        this.totalTitles = totalTitles;
    }

    public int getTotalAvailableCopies() {
        return totalAvailableCopies;
    }

    public void setTotalAvailableCopies(int totalAvailableCopies) {
        this.totalAvailableCopies = totalAvailableCopies;
    }

    public int getTotalIssuedCopies() {
        return totalIssuedCopies;
    }

    public void setTotalIssuedCopies(int totalIssuedCopies) {
        this.totalIssuedCopies = totalIssuedCopies;
    }

    public int getTotalDamagedLostCopies() {
        return totalDamagedLostCopies;
    }

    public void setTotalDamagedLostCopies(int totalDamagedLostCopies) {
        this.totalDamagedLostCopies = totalDamagedLostCopies;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }
}

