# Quantitative Financial Risk Management: Rolling VaR & Expected Shortfall

A Java and R quantitative risk modeling project developed for the **Financial Risk Management** course at the University of Verona. 
The framework estimates daily 1-day **Value-at-Risk (VaR)** and **Expected Shortfall (ES)** on an equally weighted two-asset equity portfolio 
using a rolling-window backtesting architecture across Historical, Parametric Normal, and Monte Carlo methodologies.

---

## Methodology & Risk Measurement Setting

* **Portfolio Composition:** Equally weighted ($50\% / 50\%$) allocation across two low-correlation European equities 
	(**Intesa Sanpaolo** and **Kering**) over a 1-day investment horizon.
* **Data Window & Rolling Estimation:** Daily historical closing prices from **01/01/2019 to 31/12/2025** ($N$ trading days), 
	extracted via R. Risk metrics are estimated daily from day $n+1$ to $N$ using a rolling estimation window of **$n = 250$** trading days (~1 year).
* **Regulatory Risk Levels:**
  * **Value-at-Risk ($\text{VaR}_{\alpha}$):** Estimated at confidence level $\alpha = 1\%$ (Basel II market risk standard).
  * **Expected Shortfall ($\text{ES}_{\beta}$):** Estimated at tail probability $\beta = 2.5\%$ (Basel III expected tail loss standard).

---

## Estimation Approaches Implemented

1. **Historical Simulation (Non-Parametric):**
   Computes empirical quantiles and tail averages directly from the rolling 250-day window of realized portfolio log-returns 
   without distributional assumptions.
2. **Parametric Variance-Covariance (Normal):**
   Estimates rolling sample mean and standard deviation of log-returns to derive analytical Gaussian $\text{VaR}_{1\%}$ and $\text{ES}_{2.5\%}$.
3. **Monte Carlo Simulation ($100{,}000$ Scenarios):**
   Implemented via a dedicated MonteCarloSimulation engine that generates $100{,}000$ daily return scenarios under independent normal 
   asset log-returns calibrated on rolling historical parameter estimators, computing simulated portfolio $\text{VaR}_{1\%}$ and $\text{ES}_{2.5\%}$ 
   at each step.

---

## Project Structure

```text
financial-risk-management/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── it/univr/riskmanagement/
│   │   │       ├── DataCollectionAndPlotting.java   # Excel data ingestion and time-series visualization
│   │   │       ├── DataManagement.java              # Asset & equally-weighted portfolio log-return computation
│   │   │       ├── MonteCarloSimulation.java        # 100,000-path Gaussian return generator
│   │   │       └── RiskMeasures.java                # Historical, Normal, and Monte Carlo VaR/ES rolling estimators
│   │   └── resources/
│   │       ├── Asset1.xlsx                          # Intesa Sanpaolo historical data (2019–2025)
│   │       └── Asset2.xlsx                          # Kering historical data (2019–2025)
│   └── test/
│       └── java/
│           └── it/univr/riskmanagement/
│               └── Tests.java                       # Main execution driver, parameter setup, and comparative plots
└── pom.xml

```
---   

## Authors & Contributors
Developed as a Financial Risk Management project at the University of Verona by:
- Valentina Roseo
- Giulia Cabella
- Martina Zampieri
- Sabrina Gentile
- Thomas Pauletti
