/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: October, 2013													      *
*******************************************************************************/
package com.mishra;

import java.lang.*; //including Java packages used by this program
import java.sql.*;
import com.mishra.*;

public class CheckingAccount
{   //Instance Variables
	private String CheckingAccountNumber, CustomerName, CustomerID;
	private float Balance = -1, Amount = -1;

		public CheckingAccount(String CA_Num, String Cust_Name, String Cust_ID, String Amt) { //Constructor One with three parameters
		CheckingAccountNumber = CA_Num;
		CustomerName = Cust_Name;
		CustomerID = Cust_ID;
		//Balance = Float.parseFloat(Bal);
		Amount = Float.parseFloat(Amt);
	}



	public CheckingAccount(String CA_Num) { //Constructor Two with one parameter
		CheckingAccountNumber = CA_Num;
	}
	public CheckingAccount() { //Constructor with no parameters for fetching the account no.
		}


    public boolean openAcct() {
	     boolean done = false;
				try {
				    if (!done) {
				        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
				        Connection DBConn = ToDB.openConn();
				        PreparedStatement Stmt = DBConn.prepareStatement("SELECT CheckingAccountNumber FROM CheckingAccount WHERE CheckingAccountNumber = ?");
				        Stmt.setString(1, CheckingAccountNumber);
				        ResultSet Rslt = Stmt.executeQuery(); //Inquire if the account number exsits.
				        done = !Rslt.next();
				        Stmt.close();
				        if (done) {
						    PreparedStatement Insert = DBConn.prepareStatement("INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)");
						    Insert.setString(1, CheckingAccountNumber);
						    Insert.setString(2, CustomerName);
						    Insert.setFloat(3, Amount);
						    Insert.setString(4, CustomerID);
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
	public String getAccno(String C_ID) {  //Method to return a CheckingAccount No.
			try {
			        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
			        Connection DBConn = ToDB.openConn();
			        PreparedStatement Stmt = DBConn.prepareStatement("SELECT CheckingAccountNumber FROM CheckingAccount WHERE CustomerID = ?");
			        Stmt.setString(1, C_ID);
			        ResultSet Rslt = Stmt.executeQuery();

			        while (Rslt.next()) {
					CheckingAccountNumber = Rslt.getString("CheckingAccountNumber");

				    }
				    Stmt.close();
				    ToDB.closeConn();
			}
		    catch(java.sql.SQLException e)
		    {
					 System.out.println("SQLException: " + e);
					 while (e != null)
					 {   System.out.println("SQLState: " + e.getSQLState());
						 System.out.println("Message: " + e.getMessage());
						 System.out.println("Vendor: " + e.getErrorCode());
						 e = e.getNextException();
						 System.out.println("");
					 }
		    }
		    return CheckingAccountNumber;
	}
    public float getBalance() {  //Method to return a CheckingAccount balance
		try {
		        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
		        Connection DBConn = ToDB.openConn();
		        PreparedStatement Stmt = DBConn.prepareStatement("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?");
		        Stmt.setString(1, CheckingAccountNumber);
		        ResultSet Rslt = Stmt.executeQuery();

		        while (Rslt.next()) {
					Balance = Rslt.getFloat(1);
			    }
			    Stmt.close();
			    ToDB.closeConn();
		}
	    catch(java.sql.SQLException e)
	    {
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
	    {
				 System.out.println("Exception: " + e);
				 e.printStackTrace ();
	    }
	    return Balance;
	}

    public float getBalance(String ChkAcctNumber) {  //Method to return a CheckingAccount balance
		try {
		        DBConnection ToDB = new DBConnection(); //Have a connection to the DB
		        Connection DBConn = ToDB.openConn();
		        PreparedStatement Stmt = DBConn.prepareStatement("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?");
		        Stmt.setString(1, ChkAcctNumber);
		        ResultSet Rslt = Stmt.executeQuery();

		        while (Rslt.next()) {
					Balance = Rslt.getFloat(1);
			    }
			    Stmt.close();
			    ToDB.closeConn();
		}
	    catch(java.sql.SQLException e)
	    {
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
	    {
				 System.out.println("Exception: " + e);
				 e.printStackTrace ();
	    }
	    return Balance;
	}

	public boolean deposit(String C_ID){

			boolean done= !CheckingAccountNumber.equals("") && !CustomerID.equals("");

			try{
				if(done){
					DBConnection DBconn = new DBConnection();
					Connection conn = DBconn.openConn();
					PreparedStatement select = conn.prepareStatement("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ? AND CustomerID = ?");
					select.setString(1, CheckingAccountNumber);
					select.setString(2, C_ID);
					ResultSet reslt = select.executeQuery();
					done = reslt.next();
					if (done) {
						Balance = reslt.getFloat(1) + Amount;
					}
					select.close();
					if (done) {
						PreparedStatement update = conn.prepareStatement("UPDATE CheckingAccount SET Balance = ? WHERE CheckingAccountNumber = ? AND CustomerID = ?");
						update.setFloat(1, Balance);
						update.setString(2, CheckingAccountNumber);
						update.setString(3, C_ID);
						done = update.executeUpdate() == 1;
						update.close();
					}
					DBconn.closeConn();
					}
				}

			catch (SQLException e){
				System.out.println("SQLException" + e);
				done= false;
				System.out.println("SQLExceptionState" + e.getSQLState());
				System.out.println("message" + e.getMessage());
				System.out.println("vendor" + e.getErrorCode());
				e.getNextException();
				System.out.println("");
			}

			catch (java.lang.Exception e){
				done = false;
				System.out.println("Exception" + e);
				e.printStackTrace();
			}

			return done;
	}
	public boolean Withdraw(String C_ID){

			boolean done = !CheckingAccountNumber.equals("") && !CustomerID.equals("");

			try{
				if(done){
					DBConnection DBconn = new DBConnection();
					Connection Conn = DBconn.openConn();
					PreparedStatement select = Conn.prepareStatement("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ? AND CustomerID = ?");
					select.setString(1, CheckingAccountNumber);
					select.setString(2, C_ID);
					ResultSet rslt = select.executeQuery();
					done = rslt.next();
					if (done) {
						Balance = rslt.getFloat(1);
					}
					select.close();
					done = done && Balance >= Amount;
					if (done) {
						Balance = Balance - Amount;
						PreparedStatement update = Conn.prepareStatement("UPDATE CheckingAccount SET Balance = ? WHERE CheckingAccountNumber = ? AND CustomerID = ?");
						update.setFloat(1, Balance);
						update.setString(2, CheckingAccountNumber);
						update.setString(3, C_ID);
						done = update.executeUpdate() == 1;
						update.close();
					}
					DBconn.closeConn();
				}
			}
			catch (java.sql.SQLException e){
				done = false;
				System.out.println("SQLException" + e);
				while (e != null){
					System.out.println("SqlExceptionState" + e.getSQLState());
					System.out.println("Message"+ e.getMessage());
					System.out.println("Vendor"+ e.getErrorCode());

					e = e.getNextException();
					System.out.println("");

				}
			}
			catch (java.lang.Exception e){
				done = false;
				System.out.println("Exception" + e);

				e.printStackTrace();

			}
	       return done;
	   }
}
