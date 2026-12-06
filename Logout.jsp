<%
	HttpSession current = request.getSession(false);
	if (current != null)
		current.invalidate();
	response.sendRedirect("/CSCI6810/index.html");
%>
