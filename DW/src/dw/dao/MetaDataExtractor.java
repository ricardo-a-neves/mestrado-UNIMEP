package dw.dao;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;


public class MetaDataExtractor
{
	public MetaDataExtractor(BancoDados bd) throws DaoException
	{
		try
		{
			conn = DriverManager.getConnection(bd.getUri(), bd.getUsuario(), bd.getSenha());
			metaData = conn.getMetaData();
		}
		catch (Exception e)
		{
			throw new DaoException(e);
		}
	}

	public void close() throws DaoException
	{
		try
		{
			conn.close();
		}
		catch (SQLException e)
		{
			throw new DaoException(e);
		}
	}

	public ResultSet getTables() throws DaoException
	{
		try
		{
			return metaData.getTables(null, "%", "%", new String[] {"TABLE"});
		}
		catch (SQLException e)
		{
			throw new DaoException(e);
		}
	}

	public ResultSet getColumns(String catalog, String schema, String table) throws DaoException
	{
		try
		{
			return metaData.getColumns(catalog, schema, table, "%");
		}
		catch (SQLException e)
		{
			throw new DaoException(e);
		}
	}

	public ResultSet getPrimaryKey(String catalog, String schema, String table) throws DaoException
	{
		try
		{
			return metaData.getPrimaryKeys(catalog, schema, table);
		}
		catch (SQLException e)
		{
			throw new DaoException(e);
		}
	}
	
	public ResultSet getForeignKeys(String catalog, String schema, String table) throws DaoException
	{
		try
		{
			return metaData.getExportedKeys(catalog, schema, table);
		}
		catch (SQLException e)
		{
			throw new DaoException(e);
		}
	}

	private Connection conn;
	private DatabaseMetaData metaData;
}
