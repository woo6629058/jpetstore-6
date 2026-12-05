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
<%@ page pageEncoding="UTF-8"%>
<%@ include file="../common/IncludeTop.jsp"%>

<div id="BackLink"><a href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=${product.categoryId}">Return to ${product.categoryId}</a></div>
<div class="ClearFloat"></div>

<div id="Catalog">

    <div class="LicenseEntry">
        <div class="LicenseEntryText">
            <div class="LicenseEntryTitle">Pet License
                <c:choose>
                    <c:when test="${purchaseAllowed}"><span class="LicenseEntryStatus Ready">인증 완료</span></c:when>
                    <c:when test="${licenseAvailable}"><span class="LicenseEntryStatus Ready">응시 가능</span></c:when>
                    <c:otherwise><span class="LicenseEntryStatus Preparing">시험 준비 중</span></c:otherwise>
                </c:choose>
            </div>
            <div class="LicenseEntryNote">
                <c:choose>
                    <c:when test="${purchaseAllowed}">인증서가 있어 바로 구매할 수 있어요.</c:when>
                    <c:when test="${licenseAvailable}">입양 전에 사전학습과 시험을 마쳐야 구매할 수 있어요.</c:when>
                    <c:otherwise>사전학습은 지금 볼 수 있고, 시험은 곧 열려요.</c:otherwise>
                </c:choose>
            </div>
        </div>
        <c:choose>
            <c:when test="${purchaseAllowed}"><a class="LicenseEntryButton Secondary" href="${pageContext.request.contextPath}/license/study?productId=${product.productId}">사전학습 다시 보기</a></c:when>
            <c:otherwise><a class="LicenseEntryButton" href="${pageContext.request.contextPath}/license/study?productId=${product.productId}"><c:choose><c:when test="${licenseAvailable}">사전학습 시작</c:when><c:otherwise>사전학습 보기</c:otherwise></c:choose></a></c:otherwise>
        </c:choose>
    </div>

    <h2>${product.name}</h2>

    <table>
        <tr>
            <th>Item ID</th>
            <th>Product ID</th>
            <th>Description</th>
            <th>List Price</th>
            <th>&nbsp;</th>
        </tr>
        <c:forEach var="item" items="${itemList}">
            <tr>
                <td><a href="${pageContext.request.contextPath}/catalog/viewItem?itemId=${item.itemId}">${item.itemId}</a></td>
                <td>${item.product.productId}</td>
                <td>${item.attribute1} ${item.attribute2} ${item.attribute3} ${item.attribute4} ${item.attribute5} ${product.name}</td>
                <td><fmt:formatNumber value="${item.listPrice}" pattern="$#,##0.00" /></td>
                <td><c:choose><c:when test="${purchaseAllowed}"><a class="Button" href="${pageContext.request.contextPath}/cart/addItem?workingItemId=${item.itemId}">구매하기</a></c:when><c:otherwise><button class="Button" type="button" disabled="disabled" title="이 동물의 인증서를 발급받은 뒤 구매할 수 있습니다.">인증 필요</button></c:otherwise></c:choose></td>
            </tr>
        </c:forEach>
        <tr>
            <td>
            </td>
        </tr>
    </table>

</div>

<%@ include file="../common/IncludeBottom.jsp"%>
