/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/

import java.io.*;
import javax.servlet.*;  //package for GenericServlet
import javax.servlet.http.*;  //package for HttpServlet
import java.util.*;
import com.mishra.*;

public class LoginServlet extends HttpServlet {

   //Only POST is supported so credentials are never sent in a URL;
   //HttpServlet's default doGet answers 405 Method Not Allowed.
   public void doPost ( HttpServletRequest req, HttpServletResponse res )
      throws ServletException, IOException
   {
      //specifies the MIME type of the response to the browser
      res.setContentType( "text/html" );

      //returns the value associated with a parameter sent to
      //the servlet as part of a post request
      String Username = req.getParameter( "UserName" );
      String Password = req.getParameter( "PassWord" );
      Account Acct = new Account(Username, Password);
      String CustomerName = Acct.signIn();
      if (CustomerName != null && !CustomerName.equals("")){
          //Discard any pre-login session to prevent session fixation.
          HttpSession oldSession = req.getSession(false);
          if (oldSession != null)
              oldSession.invalidate();
          HttpSession session = req.getSession(true);
          session.setAttribute("Username", Username);
          session.setAttribute("CustomerName", CustomerName);
          req.getRequestDispatcher("/CSCI6810/afterlogin.jsp").forward(req, res);
      }else {
          res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
          res.getWriter().println("Invalid username or password.");
      }
   }
}
