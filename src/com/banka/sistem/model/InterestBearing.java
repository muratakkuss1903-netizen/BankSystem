package com.banka.sistem.model;

public interface InterestBearing {
	double calculateMonthlyInterest();
	void applyMonthlyInterest();
	default String getInterestInfo() {
		return "Aylık Faiz Tutarı: "  +calculateMonthlyInterest();
	}

}
