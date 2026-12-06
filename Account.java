/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													  *
*******************************************************************************/

package com.mishra;

import java.lang.*; //including Java packages used by this program
import java.sql.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import com.mishra.*;

/*
 * Passwords are stored as "base64(salt):base64(PBKDF2WithHmacSHA256 hash)" (69 chars),
 * so the Account.Password column must be at least VARCHAR(100).
 *
 * MIGRATION: rows created before hashing was introduced hold plaintext passwords and
 * will no longer validate in signIn()/changePassword(). Existing users must either
 * reset their password, or a one-off migration must re-hash every stored password
 * with hashPassword() (or a re-hash-on-login step must be added) before deployment.
 */
public class Account
{
	private static final int PBKDF2_ITERATIONS = 65536;
	private static final int SALT_BYTES = 16;
	private static final int HASH_BITS = 256;
	private static final String PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256";

	private String Username, Password, Password1, Name;

	public Account(String UN, String PassW, String PassW1, String NM) {
		Username = nullToEmpty(UN);
		Password = nullToEmpty(PassW);
		Password1 = nullToEmpty(PassW1);
		Name = nullToEmpty(NM);
	}

	public Account(String UN, String PassW) {
		Username = nullToEmpty(UN);
		Password = nullToEmpty(PassW);
		Name = "";
	}

	private static String nullToEmpty(String s) {
		return s == null ? "" : s;
	}

	static String hashPassword(String plain) throws Exception {
		byte[] salt = new byte[SALT_BYTES];
		new SecureRandom().nextBytes(salt);
		byte[] hash = pbkdf2(plain.toCharArray(), salt);
		Base64.Encoder enc = Base64.getEncoder();
		return enc.encodeToString(salt) + ":" + enc.encodeToString(hash);
	}

	static boolean verifyPassword(String plain, String stored) throws Exception {
		if (stored == null)
			return false;
		String[] parts = stored.split(":");
		if (parts.length != 2)
			return false;
		Base64.Decoder dec = Base64.getDecoder();
		byte[] salt, expected;
		try {
			salt = dec.decode(parts[0]);
			expected = dec.decode(parts[1]);
		} catch (IllegalArgumentException e) {
			return false;
		}
		byte[] actual = pbkdf2(plain.toCharArray(), salt);
		return MessageDigest.isEqual(expected, actual);
	}

	private static byte[] pbkdf2(char[] password, byte[] salt) throws Exception {
		KeySpec spec = new PBEKeySpec(password, salt, PBKDF2_ITERATIONS, HASH_BITS);
		return SecretKeyFactory.getInstance(PBKDF2_ALGORITHM).generateSecret(spec).getEncoded();
	}

    public boolean signUp() {
		boolean done = !Username.equals("") && !Password.equals("") && !Password1.equals("") && Password.equals(Password1);
		try {
		    if (done) {
		        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
		        Connection DBConn = ToDB.openConn();
		        PreparedStatement Stmt = DBConn.prepareStatement("SELECT Username FROM Account WHERE Username = ?");
		        Stmt.setString(1, Username);
		        ResultSet Rslt = Stmt.executeQuery(); //Inquire if the username exsits.
		        done = done && !Rslt.next();
		        Stmt.close();
		        if (done) {
				    PreparedStatement Insert = DBConn.prepareStatement("INSERT INTO Account(Username, Password, Name) VALUES (?, ?, ?)"); //Save the username, password hash and Name
				    Insert.setString(1, Username);
				    Insert.setString(2, hashPassword(Password));
				    Insert.setString(3, Name);
				    Insert.executeUpdate();
				    Insert.close();
			    }
			    ToDB.closeConn();
			}
		}
	    catch(java.sql.SQLException e)
	    {         done = false;
				 System.out.println("SQLException: " + e);
				 while (e != null)
				 {   System.out.println("SQLState: " + e.getSQLState());
					 System.out.println("Message: " + e.getMessage());
					 System.out.println("Vendor: " + e.getErrorCode());
					 e = e.getNextException();
					 System.out.println("");
				 }
	    }
	    catch (java.lang.Exception e)
	    {         done = false;
				 System.out.println("Exception: " + e);
				 e.printStackTrace ();
	    }
	    return done;
	}

  /** Returns the customer's name on success, or "" when the credentials are invalid. */
  public String signIn()
  {
		boolean done = !Username.equals("") && !Password.equals("");
		String result = "";
		try
		{
		    if (done)
		    {
		        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
		        Connection DBConn = ToDB.openConn();
		        PreparedStatement Stmt = DBConn.prepareStatement("SELECT Name, Password FROM Account WHERE Username = ?");
		        Stmt.setString(1, Username);
		        ResultSet Rslt = Stmt.executeQuery(); //Inquire if the username exsits.
		        if (Rslt.next() && verifyPassword(Password, Rslt.getString(2)))
		        {
				     Name = Rslt.getString(1);
				     result = Name == null ? "" : Name;
			    }
			    Stmt.close();
			    ToDB.closeConn();
			}

	    }
	    catch(java.sql.SQLException e)
	    {         result = "";
				 System.out.println("SQLException: " + e);
				 while (e != null)
				 {   System.out.println("SQLState: " + e.getSQLState());
					 System.out.println("Message: " + e.getMessage());
					 System.out.println("Vendor: " + e.getErrorCode());
					 e = e.getNextException();
					 System.out.println("");
				 }
	    }
	    catch (java.lang.Exception e)
	    {         result = "";
				 System.out.println("Exception: " + e);
				 e.printStackTrace ();
	    }
	    return result;
	}

	public boolean changePassword(String NewPassword) {	//5
		boolean done = false;
		if (NewPassword == null || NewPassword.equals(""))
			return false;
		try {		//20
		        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
		        Connection DBConn = ToDB.openConn();
		        PreparedStatement Stmt = DBConn.prepareStatement("SELECT Password FROM Account WHERE Username = ?");
		        Stmt.setString(1, Username);
		        ResultSet Rslt = Stmt.executeQuery(); //Inquire if the username exsits.
		        boolean verified = Rslt.next() && verifyPassword(Password, Rslt.getString(1));
		        Stmt.close();
		        if (verified) {
				    PreparedStatement Update = DBConn.prepareStatement("UPDATE Account SET Password = ? WHERE Username = ?");
				    Update.setString(1, hashPassword(NewPassword));
				    Update.setString(2, Username);
				    done = Update.executeUpdate() == 1;
				    Update.close();
				}
		        ToDB.closeConn();
		}
	    catch(java.sql.SQLException e)		//5
	    {         done = false;
				 System.out.println("SQLException: " + e);
				 while (e != null)
				 {   System.out.println("SQLState: " + e.getSQLState());
					 System.out.println("Message: " + e.getMessage());
					 System.out.println("Vendor: " + e.getErrorCode());
					 e = e.getNextException();
					 System.out.println("");
				 }
	    }
	    catch (java.lang.Exception e)
	    {         done = false;
				 System.out.println("Exception: " + e);
				 e.printStackTrace ();
	    }
	    return done;
	}
}
