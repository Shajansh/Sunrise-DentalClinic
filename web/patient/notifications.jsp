<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="com.sunrisedental.model.Notification" %>

<%
    List<Notification> list =
            (List<Notification>) request.getAttribute("notifications");

    if (list == null) {
        list = new ArrayList<>();
    }

    String cp =
            request.getContextPath();

    int unread = 0;

    for (Notification n : list) {
        if (!n.isRead()) {
            unread++;
        }
    }
%>

<!DOCTYPE html>

<html>

<head>

    <meta charset="UTF-8">

    <meta
        name="viewport"
        content="width=device-width,initial-scale=1"
    >

    <title>
        Notifications | Sunrise Dental Clinic
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <section class="clinic-hero-card">

            <h1>
                Notifications
            </h1>

            <p>
                Appointment, clinical-review and billing updates
                from Sunrise Dental Clinic.
            </p>

            <div class="clinic-hero-meta">

                <span>
                    <%= unread %> unread
                </span>

                <span>
                    <%= list.size() %> total
                </span>

            </div>

        </section>


        <section class="clinic-panel clinic-section-gap">


            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Recent Updates
                    </h2>

                    <p>
                        Your clinic activity and status messages
                    </p>

                </div>


                <%
                    if (unread > 0) {
                %>

                    <form
                        method="post"
                        action="<%= cp %>/patient/notifications"
                    >

                        <input
                            type="hidden"
                            name="action"
                            value="readAll"
                        >

                        <button
                            type="submit"
                            class="btn btn-sm btn-outline"
                        >
                            Mark all read
                        </button>

                    </form>

                <%
                    }
                %>

            </div>


            <div class="clinic-panel-body">

                <%
                    if (list.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        No notifications yet. Appointment decisions,
                        medical updates and billing notices will appear here.
                    </div>

                <%
                    } else {

                        for (Notification n : list) {
                %>


                            <div class="workflow-card <%= n.isRead() ? "" : "urgent" %>">

                                <div class="workflow-top">


                                    <div>

                                        <div class="workflow-title">

                                            <%= n.getTitle() %>

                                            <%
                                                if (!n.isRead()) {
                                            %>

                                                <span class="clinic-badge unread">
                                                    New
                                                </span>

                                            <%
                                                }
                                            %>

                                        </div>


                                        <div class="workflow-meta">
                                            <%= n.getMessage() %>
                                        </div>


                                        <div class="workflow-meta">

                                            <%=
                                                n.getType() == null
                                                ? "UPDATE"
                                                : n.getType()
                                            %>

                                            ·

                                            <%=
                                                n.getCreatedAt() == null
                                                ? ""
                                                : n.getCreatedAt()
                                            %>

                                        </div>

                                    </div>


                                    <div>

                                        <%
                                            if (!n.isRead()) {
                                        %>

                                            <form
                                                method="post"
                                                action="<%= cp %>/patient/notifications"
                                            >

                                                <input
                                                    type="hidden"
                                                    name="action"
                                                    value="read"
                                                >

                                                <input
                                                    type="hidden"
                                                    name="notificationId"
                                                    value="<%= n.getNotificationId() %>"
                                                >

                                                <button
                                                    type="submit"
                                                    class="btn btn-sm btn-outline"
                                                >
                                                    Mark read
                                                </button>

                                            </form>

                                        <%
                                            } else {
                                        %>

                                            <span class="clinic-badge">
                                                Read
                                            </span>

                                        <%
                                            }
                                        %>

                                    </div>

                                </div>

                            </div>


                <%
                        }
                    }
                %>

            </div>

        </section>

    </div>

</body>

</html>