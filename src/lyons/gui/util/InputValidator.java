package lyons.gui.util;

/**
 * 输入校验工具
 */
public final class InputValidator
{
	private static final String PRICE_REGEX = "(([1-9][0-9]*)\\.([0-9]{2}))|[0]\\.([0-9]{2})";
	private static final String POSITIVE_INT_REGEX = "([1-9])|([1-9][0-9]+)";

	private InputValidator()
	{
	}

	public static boolean isNotBlank(String text)
	{
		return text != null && text.trim().length() > 0;
	}

	public static Double parsePrice(String text)
	{
		if (text == null || !text.matches(PRICE_REGEX))
		{
			return null;
		}
		return Double.parseDouble(text);
	}

	public static Integer parsePositiveInt(String text)
	{
		if (text == null || !text.matches(POSITIVE_INT_REGEX))
		{
			return null;
		}
		return Integer.parseInt(text);
	}
}
