<%
	HttpSession current = request.getSession(false);
	if (current != null)
		current.invalidate();
	response.sendRedirect(request.getContextPath() + "/CSCI6810/index.html");
%>
