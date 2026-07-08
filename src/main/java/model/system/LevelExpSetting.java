package model.system;

public class LevelExpSetting {

	private int id;
	private long base_exp;
	private double growth_rate;

	public LevelExpSetting() {
		super();
	}

	public LevelExpSetting(long base_exp, double growth_rate) {
		super();
		this.base_exp = base_exp;
		this.growth_rate = growth_rate;
	}

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public long get_base_exp() {
		return base_exp;
	}

	public void set_base_exp(long base_exp) {
		this.base_exp = base_exp;
	}

	public double get_growth_rate() {
		return growth_rate;
	}

	public void set_growth_rate(double growth_rate) {
		this.growth_rate = growth_rate;
	}
}
