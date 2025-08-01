package dw.dao;


public class DaoException extends Exception
{
	public DaoException(Throwable t)
	{
		super(t.getMessage(), t);
	}
	
	public DaoException(String msg)
	{
		super(msg);
	}
}
