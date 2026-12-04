<%--

       Copyright 2010-2026 the original author or authors.

       Licensed under the Apache License, Version 2.0 (the "License");
       you may not use this file except in compliance with the License.
       You may obtain a copy of the License at

          https://www.apache.org/licenses/LICENSE-2.0

       Unless required by applicable law or agreed to in writing, software
       distributed under the License is distributed on an "AS IS" BASIS,
       WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
       See the License for the specific language governing permissions and
       limitations under the License.

--%>
<%@ include file="../common/IncludeTop.jsp"%>

<div id="Catalog">
    <form method="post" action="${pageContext.request.contextPath}/account/edit">
        <input type="hidden" name="username" value="${account.username}" />

        <h3>User Information</h3>

        <table>
            <tr>
                <td>User ID:</td>
                <td>${account.username}</td>
            </tr>
            <tr>
                <td>New password:</td>
                <td><input type="password" name="password" /></td>
            </tr>
            <tr>
                <td>Repeat password:</td>
                <td><input type="password" name="repeatedPassword" /></td>
            </tr>
        </table>

        <%@ include file="IncludeAccountFields.jsp"%>

        <input type="submit" name="editAccount" value="Save Account Information" />

    </form>

    <p><a href="${pageContext.request.contextPath}/order/list">My Orders</a></p>
    <h3 class="SectionTitle">입양 인증서</h3>
    <c:choose><c:when test="${empty certificates}"><p>발급된 인증서가 없습니다. 각 동물의 시험에 합격하면 인증서가 목록에 추가됩니다.</p></c:when><c:otherwise>
        <div class="LicenseTableScroll"><table><tr><th>인증 동물</th><th>합격일</th><th>인증 번호</th><th>인증서</th></tr>
            <c:forEach var="certificate" items="${certificates}"><tr>
                <td><c:out value="${certificateProducts[certificate.productId].name}" /> (<c:out value="${certificate.productId}" />)</td>
                <td><fmt:formatDate value="${certificate.issuedAt}" pattern="yyyy-MM-dd HH:mm" timeZone="Asia/Seoul" /></td>
                <td><c:out value="${certificate.certNo}" /></td>
                <td><a class="Button" href="${pageContext.request.contextPath}/license/certificate/print?certNo=${certificate.certNo}">인증서 보기</a></td>
            </tr></c:forEach>
        </table></div>
    </c:otherwise></c:choose>
</div>

<%@ include file="../common/IncludeBottom.jsp"%>
