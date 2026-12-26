package ObjectTypeConvertersImpl;

import ObjectTypeConversion.LocationRelative;
import ObjectTypeConversion.StringToObjectConverter;

public class LocationRelativeConverter implements StringToObjectConverter 
{
	
	@Override
	public String toString()
	{
		return LocationRelativeConverter.class.toString();
	}

	@Override
	public int numberOfArgs() 
	{
		return 1;
	}

	@Override
	public Class<?> getDefinitionClass() 
	{
		return LocationRelative.class;
	}

	@Override
	public Object getDefaultNullValue() 
	{
		return null;
	}

	@Override
	public Object conversionCall(String... args) 
	{
		return conversionCallIsBlankCheck(args)
				? getDefaultNullValue()
				: LocationRelative.getLocationRelative(args[0]);
	}

	@Override
	public String conversionCallStringXml(String... args) 
	{
		return args[0];
	}

}
