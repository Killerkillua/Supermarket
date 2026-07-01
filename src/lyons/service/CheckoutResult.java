package lyons.service;

/**
 * 购物结算结果
 */
public final class CheckoutResult
{
	private final boolean success;
	private final String message;
	private final double change;

	public CheckoutResult(boolean success, String message, double change)
	{
		this.success = success;
		this.message = message;
		this.change = change;
	}

	public boolean isSuccess()
	{
		return success;
	}

	public String getMessage()
	{
		return message;
	}

	public double getChange()
	{
		return change;
	}
}
