package com.stocktrading.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name="portfolio_snapshots", uniqueConstraints=@UniqueConstraint(columnNames={"portfolio_id","snapshot_date"}))
public class PortfolioSnapshot {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="portfolio_id") private Portfolio portfolio;
    @Column(nullable=false, precision=19, scale=4) private BigDecimal totalInvestment;
    @Column(nullable=false, precision=19, scale=4) private BigDecimal currentValue;
    @Column(nullable=false) private LocalDate snapshotDate;
    public PortfolioSnapshot(){}
    public Long getId(){return id;}
    public Portfolio getPortfolio(){return portfolio;} public void setPortfolio(Portfolio v){portfolio=v;}
    public BigDecimal getTotalInvestment(){return totalInvestment;} public void setTotalInvestment(BigDecimal v){totalInvestment=v;}
    public BigDecimal getCurrentValue(){return currentValue;} public void setCurrentValue(BigDecimal v){currentValue=v;}
    public LocalDate getSnapshotDate(){return snapshotDate;} public void setSnapshotDate(LocalDate v){snapshotDate=v;}
}
