<%@ page session="false" %>
<%
	HttpSession current = request.getSession(false);
	if (current != null)
		current.invalidate();
	response.setHeader("Cache-Control", "no-store");
%>
<HTML><HEAD><TITLE>Logged out</TITLE></HEAD>
<BODY>
<!-- Logout may be clicked inside a frame; replace the whole window so no account data stays on screen. -->
<SCRIPT>window.top.location.replace("/CSCI6810/index.html");</SCRIPT>
You have been logged out. <A HREF="/CSCI6810/index.html" TARGET="_top">Return to the home page</A>
</BODY></HTML>
