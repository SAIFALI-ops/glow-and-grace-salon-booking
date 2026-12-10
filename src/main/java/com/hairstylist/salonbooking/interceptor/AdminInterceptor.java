
package com.hairstylist.salonbooking.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.hairstylist.salonbooking.entity.Customer;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        HttpSession session = request.getSession(false);

        Object loggedInUser = session != null
                ? session.getAttribute("loggedInCustomer")
                : null;

        if (!(loggedInUser instanceof Customer)) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );

            return false;
        }

        Customer customer = (Customer) loggedInUser;

        if (!"ADMIN".equalsIgnoreCase(customer.getRole())) {

            response.sendRedirect(
                    request.getContextPath() + "/"
            );

            return false;
        }

        return true;
    }
}
