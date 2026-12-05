/*
 *    Copyright 2010-2026 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
(function () {
  "use strict";
  var nav = document.querySelector(".LicenseStudyNav");
  if (!nav) { return; }
  var links = Array.from(nav.querySelectorAll("a[href^='#']"));
  function select(hash) {
    links.forEach(function (link) {
      if (link.getAttribute("href") === hash) { link.setAttribute("aria-current", "location"); }
      else { link.removeAttribute("aria-current"); }
    });
  }
  links.forEach(function (link) {
    link.addEventListener("click", function () { select(link.getAttribute("href")); });
  });
  window.addEventListener("hashchange", function () { select(window.location.hash || links[0].getAttribute("href")); });
  if (links.length) { select(window.location.hash || links[0].getAttribute("href")); }
}());
