package it.univr.riskmanagement;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Arrays;

/*
The test class outputs all plots taking the model parameters as inputs. 
*/

public class Tests {

	public static void main(String[] args) throws IOException {
		DataManagement tester = new DataManagement();
		
		// Plot prices of Asset 1 (Intesa Sanpaolo)
        tester.plotPricesAsset1();

        // Plot prices of Asset 2 (Kering)
        tester.plotPricesAsset2();
		
        // Budget allocated to each asset (100.000 equally split)
		double budget1 = 50000;
		double budget2 = 50000;
		
		//Plot portfolio log-returns
		double[] returns = tester.plotPortfolioReturns(budget1,  budget2);
		
		//Align dates with returns 
        LocalDate[] dates = Arrays.copyOfRange(DataCollectionAndPlotting.getDates(), 1, DataCollectionAndPlotting.getDates().length);
		
        //Rolling window length: 250 trading days
		int windowLength = 250;
		
		//Confidence level for VaR (Basel II: alpha = 1%)
		double alphaVaR = 0.01;
		
		//Confidence level for ES (Basel III: alpha = 2,5%) 
		double alphaES = 0.025;
		
		// Number of Monte Carlo simulations
        MonteCarloSimulation.S_SIMULATIONS = 100000;
        
        //Historical VaR and ES
        RiskMeasures.plotIterateHistoricalVaR(dates, returns, alphaVaR, windowLength);
        RiskMeasures.plotIterateHistoricalES(dates, returns, alphaES, windowLength);

        //Normal VaR and ES
        RiskMeasures.plotIterateNormalVaR(dates, returns, alphaVaR, windowLength);
        RiskMeasures.plotIterateNormalES(dates, returns, alphaES, windowLength);

        //Monte Carlo VaR and ES
        MonteCarloSimulation.plotIterateMonteCarloVaR(dates, returns, alphaVaR, windowLength);
        MonteCarloSimulation.plotIterateMonteCarloES(dates, returns, alphaES, windowLength);
    }
}
