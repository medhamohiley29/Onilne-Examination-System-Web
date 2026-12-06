<%@ tag body-content="empty" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="name" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<svg class="icon" viewBox="0 0 24 24" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
<c:choose>
<c:when test="${name == 'grid'}"><rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/></c:when>
<c:when test="${name == 'user'}"><circle cx="12" cy="7.5" r="4"/><path d="M4.5 21c.6-4.4 3.6-7 7.5-7s6.900 2.600 7.500 7"/></c:when>
<c:when test="${name == 'users'}"><circle cx="9" cy="8" r="3.500"/><path d="M2.500 20c.5-3.800 3-6 6.500-6s6 2.200 6.500 6"/><path d="M16 4.800a3.500 3.500 0 0 1 0 6.400M18 14.500c2 .8 3.200 2.700 3.500 5.500"/></c:when>
<c:when test="${name == 'doc'}"><rect x="5" y="2.500" width="14" height="19" rx="2.500"/><path d="M9 8.500h6M9 12.500h6M9 16.500h4"/></c:when>
<c:when test="${name == 'chart'}"><rect x="4" y="12" width="4" height="9" rx="1"/><rect x="10" y="4" width="4" height="17" rx="1"/><rect x="16" y="9" width="4" height="12" rx="1"/></c:when>
<c:when test="${name == 'gear'}"><circle cx="12" cy="12" r="3"/><path d="M12 2.500v3M12 18.500v3M2.500 12h3M18.500 12h3M5.300 5.300l2.100 2.100M16.600 16.600l2.100 2.100M18.700 5.300l-2.100 2.100M7.400 16.600l-2.100 2.100"/><circle cx="12" cy="12" r="6.500"/></c:when>
<c:when test="${name == 'logout'}"><path d="M10 3H5v18h5M11 12h10M17 8l4 4-4 4"/></c:when>
<c:when test="${name == 'bell'}"><path fill="currentColor" d="M5 17l1-1.500v-5C6 6.500 8.700 3.500 12 3.500s6 3 6 7v5l1 1.500z"/><path d="M10 20.500a2.200 2.200 0 0 0 4 0"/></c:when>
<c:when test="${name == 'calendar'}"><rect x="3" y="5" width="18" height="16" rx="2.500"/><path d="M3 10h18M8 3v4M16 3v4"/></c:when>
<c:when test="${name == 'bolt'}"><path fill="currentColor" stroke="none" d="M13.500 2L4.500 13.500H11L10 22l9.500-12.500H13z"/></c:when>
<c:when test="${name == 'check'}"><circle cx="12" cy="12" r="10" fill="currentColor" stroke="none"/><path stroke="#fff" d="M7.500 12.500l3 3 6-6.500"/></c:when>
<c:when test="${name == 'x'}"><circle cx="12" cy="12" r="10" fill="currentColor" stroke="none"/><path stroke="#fff" d="M8.500 8.500l7 7M15.500 8.500l-7 7"/></c:when>
<c:when test="${name == 'chevronRight'}"><path d="M9 6l6 6-6 6"/></c:when>
<c:when test="${name == 'chevronDown'}"><path d="M6 9l6 6 6-6"/></c:when>
<c:when test="${name == 'arrowRight'}"><path d="M4 12h15M14 7l5 5-5 5"/></c:when>
<c:when test="${name == 'cap'}"><path fill="currentColor" stroke="none" d="M12 3l11 5.500L12 14 1 8.500zM5.500 11.500V16c2.500 3 10.500 3 13 0v-4.500L12 15z"/><path d="M21 9.500V16"/></c:when>
<c:when test="${name == 'book'}"><rect x="4" y="3" width="16" height="18" rx="2.500"/><path d="M8 3v18M11.500 8h5"/></c:when>
<c:when test="${name == 'lock'}"><rect x="5" y="11" width="14" height="10" rx="2.500"/><path d="M8 11V8a4 4 0 0 1 8 0v3"/></c:when>
<c:when test="${name == 'save'}"><rect x="4" y="4" width="16" height="16" rx="2.500"/><path d="M8 4v5h8V4M8 20v-7h8v7"/></c:when>
<c:when test="${name == 'info'}"><circle cx="12" cy="12" r="10" fill="currentColor" stroke="none"/><path stroke="#fff" d="M12 11v5.500M12 7.500v.1"/></c:when>
<c:when test="${name == 'image'}"><rect x="3" y="5" width="18" height="14" rx="2.500"/><circle cx="9" cy="10" r="2"/><path d="M3.500 17l6.500-4.500 4 3 2.500-2 4 3.500"/></c:when>
<c:when test="${name == 'palette'}"><path d="M12 3a9 9 0 0 0 0 18c1.500 0 2-1.200 1.300-2.300-.8-1.400 0-2.900 1.700-2.900h2c2.500 0 4-1.800 4-4.300C21 6.700 17 3 12 3z"/><path d="M8 11.500v.1M11.500 7.500v.1M16 8.500v.1"/></c:when>
<c:when test="${name == 'help'}"><circle cx="12" cy="12" r="9.500"/><path d="M9.300 9.300a2.800 2.800 0 1 1 3.800 2.600c-.8.300-1.100 1-1.100 1.800M12 17v.1"/></c:when>
<c:when test="${name == 'clock'}"><circle cx="12" cy="12" r="9.500"/><path d="M12 6.500V12l3.500 2"/></c:when>
</c:choose>
</svg>
