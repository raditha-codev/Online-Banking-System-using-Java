<!--
/******************************************************************************
*	Program Author: Kavita for CSCI 6810 Java and the Internet	  *
*	Date: November, 2018													  *
*******************************************************************************/
-->
<%@ page import="java.io.*" %>
<%@ page import="java.util.*" %>
<%@ page import="java.lang.*" %>
<%@ page import="com.mishra.*" %>
<%@ include file="AuthCheck.jspf" %>

<%
	String UName = SessionUsername;

	CheckingAccount ca = new CheckingAccount();
	String CheckingNumber = ca.getAccno(UName);
	float CheckingBalance = CheckingNumber == null ? 0 : ca.getBalance(CheckingNumber);
	SavingAccount sa = new SavingAccount();
	String SavingNumber = sa.getAccno(UName);
	float SavingBalance = SavingNumber == null ? 0 : sa.getBalance(SavingNumber);
%>
<%!
	private static String lastFour(String acctNo) {
		if (acctNo == null)
			return "-";
		return acctNo.length() <= 4 ? acctNo : acctNo.substring(acctNo.length() - 4);
	}
%>

<HTML><HEAD></HEAD>
<BODY>
    <FORM NAME="AccountOverviewForm" ACTION="" METHOD ="POST">

        <TABLE cellPadding=3 ALIGN='center'>

            <TR bgcolor='#F1F1FD'>
                <td> Account Type</td>
		<td> Account Number</td>
          	<td> Balance</td>
            </TR>
            <TR bgcolor='#F1F1FD'>
	        <td><%= "Checking Account" %></td> 
		<td><%= HtmlUtil.escape(lastFour(CheckingNumber)) %></td>
		<td><%= CheckingNumber == null ? "-" : String.valueOf(CheckingBalance) %></td>
            </TR>
            <TR bgcolor='#F1F1FD'>
	    	<td><%= "Saving Account" %></td> 
		<td><%= HtmlUtil.escape(lastFour(SavingNumber)) %></td>
		<td><%= SavingNumber == null ? "-" : String.valueOf(SavingBalance) %></td>
            </TR>
            </TABLE><BR>
		<CENTER><INPUT TYPE="SUBMIT" NAME='submitBNTN' VALUE='Refresh'></CENTER><BR>
		
	</FORM>

	</BODY>
	</HTML>
<SCRIPT LANGUAGE='JavaScript'>
</SCRIPT>