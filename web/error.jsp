<%@ page contentType="text/html" pageEncoding="UTF-8" %>

<!DOCTYPE html>

<html>

<head>

    <meta charset="UTF-8">

    <title>
        Error - Sunrise Dental Clinic
    </title>

</head>

<body style="font-family:Arial,sans-serif;background:#f4f7fb;padding:40px;">

    <div style="max-width:700px;margin:auto;background:white;padding:30px;border-radius:12px;box-shadow:0 4px 18px rgba(0,0,0,.08);">

        <h2>
            Unable to complete the request
        </h2>

        <p>
            <%= request.getAttribute("error") == null
                    ? "Please return to the dashboard and try again."
                    : request.getAttribute("error") %>
        </p>

        <a href="<%= request.getContextPath() %>/login.jsp">
            Return
        </a>

    </div>

</body>

</html>