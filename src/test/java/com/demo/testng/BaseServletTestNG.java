package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Lop dung chung cho cac test Servlet (TestNG + Mockito).
 * Truoc MOI lan chay (ke ca moi dong @DataProvider): reset DataStore va tao lai mock.
 * getContextPath() tra ve "" nen sendRedirect("/products") la chuoi day du.
 */
public abstract class BaseServletTestNG {

    protected HttpServletRequest req;
    protected HttpServletResponse resp;
    protected HttpSession session;
    protected RequestDispatcher dispatcher;

    // alwaysRun = true: van chay khi loc theo group (vi du -Dgroups=smoke)
    @BeforeMethod(alwaysRun = true)
    public void baseSetUp() {
        DataStore.getInstance().reset();

        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(req.getSession(true)).thenReturn(session);
        when(req.getSession()).thenReturn(session);
    }

    // ---------- Chuan bi du lieu / session ----------

    protected void param(String name, String value) {
        when(req.getParameter(name)).thenReturn(value);
    }

    /** Session ton tai va da dang nhap (currentUser = admin). */
    protected void loggedIn() {
        User admin = DataStore.getInstance().findUserByUsername("admin").orElseThrow();
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(admin);
    }

    /** req.getSession(false) tra ve null (chua co session). */
    protected void noSession() {
        when(req.getSession(false)).thenReturn(null);
    }

    /** Session ton tai nhung chua co currentUser. */
    protected void sessionWithoutUser() {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(null);
    }

    // ---------- Kiem tra ket qua ----------

    /** Lay gia tri servlet da req.setAttribute(name, ...) (phai duoc goi dung 1 lan). */
    protected Object requestAttr(String name) {
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(req).setAttribute(eq(name), captor.capture());
        return captor.getValue();
    }

    protected void assertRequestAttrNotSet(String name) {
        verify(req, never()).setAttribute(eq(name), any());
    }

    protected void assertForwardedTo(String path) throws Exception {
        verify(req).getRequestDispatcher(path);
        verify(dispatcher).forward(req, resp);
    }

    protected void assertNotForwarded() throws Exception {
        verify(req, never()).getRequestDispatcher(anyString());
        verify(dispatcher, never()).forward(any(), any());
    }

    protected void assertRedirectedTo(String url) throws Exception {
        verify(resp).sendRedirect(url);
    }

    protected void assertNotRedirected() throws Exception {
        verify(resp, never()).sendRedirect(anyString());
    }
}
