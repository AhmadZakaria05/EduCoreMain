# توثيق واجهات EduCore البرمجية

هذا الملف يشرح واجهات REST الموجودة حاليًا في المشروع لتسهيل ربط الـ frontend بالـ backend.

## معلومات عامة

- عنوان الـ backend المحلي الافتراضي: `http://localhost:8080` (لم يتم تحديد `server.port` في إعدادات المشروع).
- جميع المسارات أدناه مكتوبة بعنوان كامل؛ إذا كان عنوان الخادم مختلفًا في بيئة النشر، استبدل `http://localhost:8080` بعنوانها الفعلي.
- الطلبات التي تحتوي JSON يجب أن ترسل الترويسة `Content-Type: application/json`.
- المسارات المحمية تتطلب: `Authorization: Bearer <accessToken>`.
- تسجيل الدخول، قراءة بيانات الكتالوج والمحتوى المنشور، إنشاء طلب عميل وتتبع الطلب مسارات عامة. باقي المسارات تتطلب تسجيل الدخول.
- إدارة المستخدمين والإعدادات وسجل التدقيق تتطلب دور `SUPER_ADMIN`. دور `EDITOR` لا يملك صلاحية هذه العمليات.
- التواريخ بصيغة `YYYY-MM-DD`، والتوقيت بصيغة ISO-8601.
- استجابات القوائم المرقمة تقبل `page` (يبدأ من صفر)، و`size`، و`sort` مثل `sort=createdAt,desc`. تحتوي الاستجابة عادةً على `content`, `totalElements`, `totalPages`, `size`, `number`, `first`, و`last`.
- عند فشل التحقق من الطلب، يعيد الـ backend خطأ `400` مع أسماء الحقول المخالفة.

## فهرس

1. [المصادقة](#1-المصادقة)
2. [المنتجات](#2-المنتجات)
3. [الفئات](#3-الفئات)
4. [طلبات العملاء وتتبعها](#4-طلبات-العملاء-وتتبعها)
5. [عروض الأسعار](#5-عروض-الأسعار)
6. [العملاء](#6-العملاء)
7. [مستخدمو الإدارة](#7-مستخدمو-الإدارة)
8. [صفحات CMS والأسئلة الشائعة](#8-صفحات-cms-والأسئلة-الشائعة)
9. [دراسات الحالة ومقاييس الأثر](#9-دراسات-الحالة-ومقاييس-الأثر)
10. [الإعدادات وسجل التدقيق والإشعارات ولوحة المعلومات](#10-الإعدادات-وسجل-التدقيق-والإشعارات-ولوحة-المعلومات)
11. [مرفقات الطلبات](#11-مرفقات-الطلبات)
12. [الأخطاء وقيم Enums](#12-الأخطاء-وقيم-enums)

---

## 1. المصادقة

### تسجيل دخول مستخدم الإدارة

- **Method وURL:** `POST http://localhost:8080/api/auth/login`
- **الوصول:** عام، لا يحتاج token.
- **الوظيفة:** التحقق من البريد وكلمة المرور، ثم إصدار JWT للمستخدم النشط.
- **يستقبل:** JSON من نوع `LoginRequest` يحتوي `email` و`password`.
- **يرجع:** `200 OK` مع `LoginResponse`: `accessToken`, `tokenType`, `expiresIn` بالثواني، وبيانات `admin`.

مثال الطلب:

```json
{
  "email": "admin@example.com",
  "password": "كلمة-المرور"
}
```

مثال استخدام التوكن بعد تسجيل الدخول:

```http
Authorization: Bearer <accessToken>
```

بيانات `admin` الراجعة تشمل `id`, `name`, `email`, `role`, `active`, `lastLoginAt`,
`createdAt`, و`updatedAt`. لا يرجع الـ backend كلمة المرور أو hash الخاص بها.

---

## 2. المنتجات

### البحث في المنتجات المنشورة

- **Method وURL:** `GET http://localhost:8080/api/products`
- **الوصول:** عام.
- **الوظيفة:** البحث في المنتجات المنشورة وغير المحذوفة منطقيًا.
- **يستقبل:** Query parameters اختيارية: `categoryId`, `availability`, `pricingMode`, `keyword`، بالإضافة إلى `page`, `size`, `sort`.
- **يرجع:** صفحة من `ProductSummaryResponse`.

مثال:
`http://localhost:8080/api/products?categoryId=2&availability=AVAILABLE_TO_ORDER&keyword=kit&page=0&size=12`

### جلب منتج باستخدام الـ slug

- **Method وURL:** `GET http://localhost:8080/api/products/slug/{slug}`
- **الوصول:** عام.
- **الوظيفة:** جلب تفاصيل منتج منشور باستخدام الـ slug، مثل `science-kit`.
- **يستقبل:** `slug` ضمن المسار.
- **يرجع:** `ProductResponse` بتفاصيل المنتج والصور والخيارات.

### البحث الإداري في المنتجات

- **Method وURL:** `GET http://localhost:8080/api/admin/products`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** عرض المنتجات الإدارية، بما فيها المنتجات غير المنشورة.
- **يستقبل:** Query parameters اختيارية: `categoryId`, `availability`, `pricingMode`، بالإضافة إلى pagination.
- **يرجع:** صفحة من `ProductSummaryResponse`.

### جلب منتج إداريًا

- **Method وURL:** `GET http://localhost:8080/api/admin/products/{id}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** جلب تفاصيل منتج بواسطة رقمه.
- **يستقبل:** `id` ضمن المسار.
- **يرجع:** `ProductResponse`.

### إنشاء منتج

- **Method وURL:** `POST http://localhost:8080/api/admin/products`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** إنشاء منتج، ويمكن إرسال الصور والخيارات مع نفس الطلب.
- **يستقبل:** JSON من نوع `CreateProductRequest`.
- **يرجع:** `201 Created` مع `ProductResponse`.

### تعديل منتج

- **Method وURL:** `PUT http://localhost:8080/api/admin/products/{id}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** تعديل بيانات المنتج.
- **يستقبل:** `id` ضمن المسار وJSON من نوع `UpdateProductRequest`.
- **يرجع:** `ProductResponse`.

### إخفاء منتج

- **Method وURL:** `DELETE http://localhost:8080/api/admin/products/{id}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** إلغاء نشر المنتج؛ لا يحذف سجل المنتج فعليًا.
- **يستقبل:** `id` ضمن المسار.
- **يرجع:** `204 No Content` بدون body.

### إضافة صورة لمنتج

- **Method وURL:** `POST http://localhost:8080/api/admin/products/{productId}/images`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** إضافة بيانات صورة إلى المنتج.
- **يستقبل:** `productId` ضمن المسار وJSON من نوع `CreateProductImageRequest`.
- **يرجع:** `201 Created` مع `ProductImageResponse`.

### تعديل صورة منتج

- **Method وURL:** `PUT http://localhost:8080/api/admin/products/images/{imageId}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** تعديل بيانات صورة موجودة.
- **يستقبل:** `imageId` ضمن المسار وJSON من نوع `UpdateProductImageRequest`.
- **يرجع:** `ProductImageResponse`.

### حذف صورة منتج

- **Method وURL:** `DELETE http://localhost:8080/api/admin/products/images/{imageId}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** حذف الصورة.
- **يستقبل:** `imageId` ضمن المسار.
- **يرجع:** `204 No Content`.

### إضافة خيار للمنتج

- **Method وURL:** `POST http://localhost:8080/api/admin/products/{productId}/options`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** إضافة خيار قابل للتخصيص إلى المنتج.
- **يستقبل:** `productId` ضمن المسار وJSON من نوع `CreateProductOptionRequest`.
- **يرجع:** `201 Created` مع `ProductOptionResponse`.

### تعديل خيار المنتج

- **Method وURL:** `PUT http://localhost:8080/api/admin/products/options/{optionId}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** تعديل خيار موجود.
- **يستقبل:** `optionId` ضمن المسار وJSON من نوع `UpdateProductOptionRequest`.
- **يرجع:** `ProductOptionResponse`.

### حذف خيار المنتج

- **Method وURL:** `DELETE http://localhost:8080/api/admin/products/options/{optionId}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** حذف الخيار.
- **يستقبل:** `optionId` ضمن المسار.
- **يرجع:** `204 No Content`.

### حقول طلبات المنتجات

- `CreateProductRequest`: `titleEn`, `titleAr`, `slug`, `descriptionEn`, `descriptionAr`,
  `specificationsEn`, `specificationsAr`, `categoryId`, `availabilityStatus`,
  `pricingMode`, `fixedPrice`, `estimatedMinPrice`, `estimatedMaxPrice`, `currency`,
  `estimatedLeadTimeDays`, `published`, `images`, `options`.
- `UpdateProductRequest`: حقول المنتج السابقة باستثناء `images` و`options`، ويضاف إليها
  `deleted`. تحديث الصور والخيارات يتم من خلال واجهاتهما المستقلة.
- `CreateProductImageRequest`: `imageUrl`, `altTextEn`, `altTextAr`, `conceptualRender`,
  `primaryImage`, `displayOrder`.
- `UpdateProductImageRequest`: نفس حقول الصورة، وكلها اختيارية.
- `CreateProductOptionRequest`: `nameEn`, `nameAr`, `type`, `allowedValuesJson`,
  `priceDelta`, `priceMultiplier`, `required`, `displayOrder`.
- `UpdateProductOptionRequest`: نفس حقول الخيار، وكلها اختيارية.

قواعد الأسعار: `FIXED` يتطلب `fixedPrice`. و`ESTIMATED` يتطلب `estimatedMinPrice` و
`estimatedMaxPrice`، ولا يجوز أن يكون الحد الأدنى أكبر من الحد الأعلى. أما
`REQUEST_A_QUOTE` فلا يتطلب سعرًا محددًا. العملة مثل `USD` يجب أن تكون رمزًا من 3 أحرف
كبيرة.

`ProductSummaryResponse` مخصص لنتائج البحث ويحتوي بيانات أساسية للمنتج والفئة والسعر
ورابط الصورة الرئيسية. أما `ProductResponse` فيحتوي تفاصيل المنتج، `images`, `options`,
`published`, `deleted`, ووقت الإنشاء والتعديل.

---

## 3. الفئات

### عرض الفئات النشطة

- **Method وURL:** `GET http://localhost:8080/api/categories`
- **الوصول:** عام.
- **الوظيفة:** جلب الفئات النشطة لاستخدامها في قائمة الفلترة أو نماذج المنتجات.
- **يستقبل:** لا شيء.
- **يرجع:** مصفوفة `CategoryResponse[]`.

### جلب فئة إداريًا

- **Method وURL:** `GET http://localhost:8080/api/admin/categories/{id}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** جلب فئة بواسطة رقمها، سواء كانت نشطة أو غير نشطة.
- **يستقبل:** `id` ضمن المسار.
- **يرجع:** `CategoryResponse`.

### إنشاء فئة

- **Method وURL:** `POST http://localhost:8080/api/admin/categories`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** إنشاء فئة جديدة.
- **يستقبل:** `CategoryRequest`: `code`, `nameEn`, `nameAr`, `descriptionEn`,
  `descriptionAr`, `slug`, `active`.
- **يرجع:** `201 Created` مع `CategoryResponse`.

### تعديل فئة

- **Method وURL:** `PUT http://localhost:8080/api/admin/categories/{id}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** تعديل بيانات الفئة.
- **يستقبل:** `id` ضمن المسار و`CategoryRequest`.
- **يرجع:** `CategoryResponse`.

### إلغاء تفعيل فئة

- **Method وURL:** `DELETE http://localhost:8080/api/admin/categories/{id}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** جعل `active=false` دون حذف السجل.
- **يستقبل:** `id` ضمن المسار.
- **يرجع:** `204 No Content`.

`CategoryResponse` يحتوي `id`, `code`, الاسمين والوصفين، `slug`, `active`,
`createdAt`, و`updatedAt`.

---

## 4. طلبات العملاء وتتبعها

### إرسال طلب جديد

- **Method وURL:** `POST http://localhost:8080/api/requests`
- **الوصول:** عام.
- **الوظيفة:** إنشاء طلب عميل وإرجاع رقم مرجعي للتتبع.
- **يستقبل:** JSON من نوع `CreateCustomerRequest`.
- **يرجع:** `201 Created` مع `CustomerRequestResponse`.

حقول `CreateCustomerRequest`: `requestType`, `contactName`, `contactEmail`,
`contactPhone`, `organization`, `city`, `country`, `organizationType`, `quantity`,
`targetDeadline`, `description`, `selectedOptionsJson`, `technicalBrief`, `productId`,
`privacyConsent`, `sourcePage`. يجب إرسال `privacyConsent: true`.

### تتبع الطلب

- **Method وURL:** `POST http://localhost:8080/api/requests/track`
- **الوصول:** عام.
- **الوظيفة:** إظهار الحالة والتحديثات والعروض المرتبطة بالطلب دون كشف الملاحظات الداخلية.
- **يستقبل:** `TrackCustomerRequestRequest`: `referenceNumber`، بالإضافة إلى البريد
  `email` أو الهاتف `phone` المطابق للطلب. يجب توفير واحد منهما على الأقل.
- **يرجع:** `PublicRequestStatusResponse` يحتوي `referenceNumber`, `status`,
  `statusHistory` العامة، `quotations` المختصرة، و`updatedAt`.

### البحث الإداري في الطلبات

- **Method وURL:** `GET http://localhost:8080/api/admin/requests`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** البحث عن الطلبات وتصفيتها.
- **يستقبل:** Query parameters اختيارية: `type`, `status`, `keyword`، بالإضافة إلى
  pagination.
- **يرجع:** `Page<CustomerRequestResponse>`.

### جلب طلب إداريًا

- **Method وURL:** `GET http://localhost:8080/api/admin/requests/{id}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** عرض الطلب كاملًا، بما فيه تفاصيل التواصل والسجل الداخلي.
- **يستقبل:** `id` ضمن المسار.
- **يرجع:** `CustomerRequestResponse`.

### تعديل طلب

- **Method وURL:** `PATCH http://localhost:8080/api/admin/requests/{id}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** تغيير الحالة أو التفاصيل أو المسؤول المعيّن وإضافة ملاحظات.
- **يستقبل:** `id` ضمن المسار و`UpdateCustomerRequest`: `status`, `quantity`,
  `targetDeadline`, `description`, `selectedOptionsJson`, `technicalBrief`,
  `assignedAdminId`, `internalNote`, `clientFacingNote`.
- **يرجع:** `CustomerRequestResponse`. يحدد الـ backend المسؤول الذي نفذ التعديل من
  التوكن، ولا يستقبل `actingAdminId` من الـ frontend.

`CustomerRequestResponse` يحتوي `id`, `referenceNumber`, نوع الطلب وحالته، بيانات العميل
والتواصل والمنتج، التفاصيل والخيارات، `assignedAdminId`, `attachments`,
`statusHistory`, ووقت الإنشاء والتعديل. الملاحظات الداخلية تظهر في هذا الرد الإداري؛
مسار التتبع العام يعيد الملاحظات الموجهة للعميل فقط.

---

## 5. عروض الأسعار

### إنشاء عرض سعر لطلب

- **Method وURL:** `POST http://localhost:8080/api/admin/requests/{requestId}/quotations`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** إنشاء عرض سعر مرتبط بطلب معين.
- **يستقبل:** `requestId` ضمن المسار و`CreateQuotationRequest`.
- **يرجع:** `201 Created` مع `QuotationResponse`.

### عرض عروض طلب

- **Method وURL:** `GET http://localhost:8080/api/admin/requests/{requestId}/quotations`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** إرجاع كل عروض السعر المرتبطة بطلب.
- **يستقبل:** `requestId` ضمن المسار.
- **يرجع:** `QuotationResponse[]`.

### جلب عرض سعر

- **Method وURL:** `GET http://localhost:8080/api/admin/quotations/{id}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** جلب عرض سعر مع بنوده.
- **يستقبل:** رقم العرض `id`.
- **يرجع:** `QuotationResponse`.

### تعديل عرض سعر

- **Method وURL:** `PUT http://localhost:8080/api/admin/quotations/{id}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** تعديل حالة العرض أو صلاحيته أو شروطه أو بنوده.
- **يستقبل:** `id` و`UpdateQuotationRequest`.
- **يرجع:** `QuotationResponse`.

`CreateQuotationRequest`: `quotationNumber`, `status`, `validUntil`, `currency`,
`termsEn`, `termsAr`, `designFee`, و`items` (مطلوبة وغير فارغة). كل بند يحتوي
`descriptionEn`, `descriptionAr`, `quantity`, `unitPrice`.

`UpdateQuotationRequest` يقبل `status`, `validUntil`, `currency`, `termsEn`, `termsAr`,
`designFee`, و`items`. إذا أرسلت `items` فالقائمة الجديدة تستبدل البنود القديمة بالكامل.
يحسب النظام `subtotal` و`total`.

`QuotationResponse` يحتوي بيانات العرض والطلب، `quotationNumber`, `status`, `validUntil`,
`designFee`, `subtotal`, `total`, `currency`, الشروط، `pdfFilePath` إن وجد، `items`,
والتوقيتات. لا توجد حاليًا واجهة HTTP مستقلة لتنزيل ملف PDF.

---

## 6. العملاء

كل المسارات في هذا القسم تتطلب Bearer token.

### البحث عن العملاء

- **Method وURL:** `GET http://localhost:8080/api/admin/clients`
- **الوظيفة:** البحث بالاسم أو البريد أو المؤسسة.
- **يستقبل:** Query اختياري `keyword` مع pagination.
- **يرجع:** `Page<ClientResponse>`.

### جلب عميل

- **Method وURL:** `GET http://localhost:8080/api/admin/clients/{id}`
- **الوظيفة:** جلب عميل واحد.
- **يستقبل:** `id` ضمن المسار.
- **يرجع:** `ClientResponse`.

### إنشاء عميل

- **Method وURL:** `POST http://localhost:8080/api/admin/clients`
- **الوظيفة:** إضافة عميل.
- **يستقبل:** `ClientRequest`: `name`, `email`, `phone`, `organization`, `city`,
  `country`, `organizationType`.
- **يرجع:** `201 Created` مع `ClientResponse`.

### تعديل عميل

- **Method وURL:** `PUT http://localhost:8080/api/admin/clients/{id}`
- **الوظيفة:** تعديل بيانات عميل.
- **يستقبل:** `id` و`ClientRequest`.
- **يرجع:** `ClientResponse`.

`ClientResponse` يحتوي حقول الطلب مع `id`, `createdAt`, و`updatedAt`.

---

## 7. مستخدمو الإدارة

تتطلب إدارة المستخدمين دور `SUPER_ADMIN`. تغيير كلمة المرور متاح للمستخدم المسجل نفسه،
ويحتاج كلمة المرور الحالية.

### عرض المستخدمين

- **Method وURL:** `GET http://localhost:8080/api/admin/users`
- **الوظيفة:** إرجاع صفحة من مستخدمي الإدارة.
- **يستقبل:** pagination.
- **يرجع:** `Page<AdminUserResponse>`.

### جلب مستخدم

- **Method وURL:** `GET http://localhost:8080/api/admin/users/{id}`
- **الوظيفة:** عرض مستخدم إدارة محدد.
- **يستقبل:** `id`.
- **يرجع:** `AdminUserResponse`.

### إنشاء مستخدم

- **Method وURL:** `POST http://localhost:8080/api/admin/users`
- **الوظيفة:** إنشاء حساب إدارة. كلمة المرور مطلوبة عند الإنشاء، ويخزنها النظام بشكل
  مشفر ولا يعيدها في الاستجابة.
- **يستقبل:** `AdminUserRequest`: `name`, `email`, `password`, `role`, `active`.
- **يرجع:** `201 Created` مع `AdminUserResponse`.

### تعديل مستخدم

- **Method وURL:** `PUT http://localhost:8080/api/admin/users/{id}`
- **الوظيفة:** تعديل بيانات مستخدم. اترك `password` فارغًا/محذوفًا للإبقاء على كلمة
  المرور الحالية.
- **يستقبل:** `id` و`AdminUserRequest`.
- **يرجع:** `AdminUserResponse`.

### تغيير كلمة مرور المستخدم الحالي

- **Method وURL:** `PATCH http://localhost:8080/api/admin/users/me/password`
- **الوظيفة:** تغيير كلمة مرور الحساب الذي يطابق الـ token الحالي.
- **يستقبل:** `ChangePasswordRequest`: `currentPassword`, `newPassword`.
- **يرجع:** `204 No Content`.

### تعطيل مستخدم

- **Method وURL:** `DELETE http://localhost:8080/api/admin/users/{id}`
- **الوظيفة:** تعطيل المستخدم دون حذف سجله.
- **يستقبل:** `id`.
- **يرجع:** `204 No Content`.

`AdminUserResponse`: `id`, `name`, `email`, `role`, `active`, `lastLoginAt`,
`createdAt`, `updatedAt`. الأدوار هي `SUPER_ADMIN` و`EDITOR`.

---

## 8. صفحات CMS والأسئلة الشائعة

### قائمة صفحات CMS المنشورة

- **Method وURL:** `GET http://localhost:8080/api/cms/pages?locale=en`
- **الوصول:** عام.
- **الوظيفة:** إرجاع الصفحات المنشورة باللغة المطلوبة.
- **يستقبل:** Query مطلوب `locale` وقيمته `en` أو `ar`.
- **يرجع:** `CmsPageResponse[]`.

### جلب صفحة CMS منشورة

- **Method وURL:** `GET http://localhost:8080/api/cms/pages/{pageKey}?locale=en`
- **الوصول:** عام.
- **الوظيفة:** جلب صفحة منشورة باستخدام المفتاح واللغة. الصفحة غير المنشورة تعامل كأنها
  غير موجودة.
- **يستقبل:** `pageKey` وQuery مطلوب `locale`.
- **يرجع:** `CmsPageResponse`.

### جلب صفحة CMS إداريًا

- **Method وURL:** `GET http://localhost:8080/api/admin/cms/pages/{pageKey}?locale=en`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** جلب صفحة CMS بما فيها المسودة غير المنشورة.
- **يستقبل:** `pageKey` وQuery مطلوب `locale`.
- **يرجع:** `CmsPageResponse`.

### إنشاء أو تعديل صفحة CMS

- **Method وURL:** `PUT http://localhost:8080/api/admin/cms/pages`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** إنشاء أو تحديث صفحة حسب `pageKey` و`locale`.
- **يستقبل:** `CmsPageRequest`: `pageKey`, `locale`, `title`, `content`, `published`.
- **يرجع:** `CmsPageResponse`.

### قائمة الأسئلة المنشورة

- **Method وURL:** `GET http://localhost:8080/api/faqs`
- **الوصول:** عام.
- **الوظيفة:** إرجاع الأسئلة المنشورة مرتبة حسب ترتيب العرض.
- **يستقبل:** لا شيء.
- **يرجع:** `FaqResponse[]`.

### قائمة كل الأسئلة للإدارة

- **Method وURL:** `GET http://localhost:8080/api/admin/faqs`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** إرجاع الأسئلة المنشورة وغير المنشورة.
- **يستقبل:** لا شيء.
- **يرجع:** `FaqResponse[]`.

### إنشاء سؤال شائع

- **Method وURL:** `POST http://localhost:8080/api/admin/faqs`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** إضافة سؤال وإجابة باللغتين.
- **يستقبل:** `FaqRequest`: `questionEn`, `questionAr`, `answerEn`, `answerAr`,
  `displayOrder`, `published`.
- **يرجع:** `201 Created` مع `FaqResponse`.

### تعديل سؤال شائع

- **Method وURL:** `PUT http://localhost:8080/api/admin/faqs/{id}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** تعديل السؤال أو الإجابة أو حالة النشر.
- **يستقبل:** `id` و`FaqRequest`.
- **يرجع:** `FaqResponse`.

### حذف سؤال شائع

- **Method وURL:** `DELETE http://localhost:8080/api/admin/faqs/{id}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** حذف السؤال.
- **يستقبل:** `id`.
- **يرجع:** `204 No Content`.

`CmsPageResponse`: `id`, `pageKey`, `locale`, `title`, `content`, `published`,
`createdAt`, `updatedAt`. و`FaqResponse` يحتوي `id`, الأسئلة والإجابات باللغتين،
`displayOrder`, `published`, والتوقيتات.

---

## 9. دراسات الحالة ومقاييس الأثر

### قائمة دراسات الحالة المنشورة

- **Method وURL:** `GET http://localhost:8080/api/case-studies`
- **الوصول:** عام.
- **الوظيفة:** عرض دراسات الحالة المنشورة فقط.
- **يستقبل:** لا شيء.
- **يرجع:** `CaseStudyResponse[]`.

### جلب دراسة منشورة

- **Method وURL:** `GET http://localhost:8080/api/case-studies/{id}`
- **الوصول:** عام.
- **الوظيفة:** جلب دراسة حالة منشورة واحدة.
- **يستقبل:** رقم الدراسة `id`.
- **يرجع:** `CaseStudyResponse`.

### قائمة كل دراسات الحالة للإدارة

- **Method وURL:** `GET http://localhost:8080/api/admin/case-studies`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** عرض المنشور والمسودات.
- **يستقبل:** لا شيء.
- **يرجع:** `CaseStudyResponse[]`.

### إنشاء دراسة حالة

- **Method وURL:** `POST http://localhost:8080/api/admin/case-studies`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** إنشاء محتوى دراسة حالة باللغتين.
- **يستقبل:** `CaseStudyRequest`.
- **يرجع:** `201 Created` مع `CaseStudyResponse`.

### تعديل دراسة حالة

- **Method وURL:** `PUT http://localhost:8080/api/admin/case-studies/{id}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** تعديل بيانات دراسة الحالة.
- **يستقبل:** `id` و`CaseStudyRequest`.
- **يرجع:** `CaseStudyResponse`.

### إخفاء دراسة حالة

- **Method وURL:** `DELETE http://localhost:8080/api/admin/case-studies/{id}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** جعل الدراسة غير منشورة.
- **يستقبل:** `id`.
- **يرجع:** `204 No Content`.

`CaseStudyRequest` يقبل العنوان، الخلفية، الحاجة المحددة، الحل، دور EduCore، الأدلة،
والخطوات القادمة باللغتين، إضافة إلى `categoryTrack`, `status`, `published`.
`CaseStudyResponse` يضيف `id` والتوقيتات.

### قائمة مقاييس الأثر المنشورة

- **Method وURL:** `GET http://localhost:8080/api/impact-metrics`
- **الوصول:** عام.
- **الوظيفة:** عرض المقاييس المعتمدة فقط، ويمكن تحديد دراسة حالة.
- **يستقبل:** Query اختياري `caseStudyId`.
- **يرجع:** `ImpactMetricResponse[]`.

### قائمة مقاييس دراسة حالة للإدارة

- **Method وURL:** `GET http://localhost:8080/api/admin/case-studies/{caseStudyId}/impact-metrics`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** عرض كل مقاييس الدراسة بما فيها غير المعتمدة.
- **يستقبل:** `caseStudyId` ضمن المسار.
- **يرجع:** `ImpactMetricResponse[]`.

### إنشاء مقياس أثر

- **Method وURL:** `POST http://localhost:8080/api/admin/impact-metrics`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** إنشاء مقياس وربطه اختياريًا بدراسة حالة.
- **يستقبل:** `ImpactMetricRequest`: `caseStudyId`, `metricKey`, `labelEn`, `labelAr`,
  `metricValue`, `verificationMethodEn`, `verificationMethodAr`, `approved`.
- **يرجع:** `201 Created` مع `ImpactMetricResponse`.

### تعديل مقياس أثر

- **Method وURL:** `PUT http://localhost:8080/api/admin/impact-metrics/{id}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** تعديل بيانات المقياس أو اعتماده.
- **يستقبل:** `id` و`ImpactMetricRequest`.
- **يرجع:** `ImpactMetricResponse` الذي يحتوي أيضًا `id` والتوقيتات.

---

## 10. الإعدادات وسجل التدقيق والإشعارات ولوحة المعلومات

### قائمة إعدادات النظام

- **Method وURL:** `GET http://localhost:8080/api/admin/settings`
- **الوصول:** `SUPER_ADMIN`.
- **الوظيفة:** إرجاع كل الإعدادات.
- **يستقبل:** لا شيء.
- **يرجع:** `SystemSettingResponse[]`.

### جلب إعداد محدد

- **Method وURL:** `GET http://localhost:8080/api/admin/settings/{key}`
- **الوصول:** `SUPER_ADMIN`.
- **الوظيفة:** جلب إعداد باستخدام مفتاحه.
- **يستقبل:** `key` ضمن المسار.
- **يرجع:** `SystemSettingResponse`.

### إنشاء أو تعديل إعداد

- **Method وURL:** `PUT http://localhost:8080/api/admin/settings`
- **الوصول:** `SUPER_ADMIN`.
- **الوظيفة:** حفظ إعداد. الإعداد الموجود الذي لا يسمح تعديله إداريًا لا يمكن تغييره.
- **يستقبل:** `SystemSettingRequest`: `settingKey`, `settingValue`, `editableByAdmin`.
- **يرجع:** `SystemSettingResponse`.

### قائمة سجل التدقيق

- **Method وURL:** `GET http://localhost:8080/api/admin/audit-logs`
- **الوصول:** `SUPER_ADMIN`.
- **الوظيفة:** عرض سجل التدقيق.
- **يستقبل:** pagination.
- **يرجع:** `Page<AuditLogResponse>`.

### سجل التدقيق لمستخدم محدد

- **Method وURL:** `GET http://localhost:8080/api/admin/audit-logs/admins/{adminId}`
- **الوصول:** `SUPER_ADMIN`.
- **الوظيفة:** عرض العمليات المرتبطة بمستخدم إدارة.
- **يستقبل:** `adminId` وpagination.
- **يرجع:** `Page<AuditLogResponse>`.

إنشاء سجل التدقيق عملية داخلية، ولا يوجد endpoint يسمح للواجهة بإضافة سجلات تدقيق مباشرة.
`AuditLogResponse` يحتوي `id`, `adminId`, `adminName`, `action`, `entityType`,
`entityId`, `details`, `ipAddress`, و`createdAt`.

### إشعارات المستخدم الحالي

- **Method وURL:** `GET http://localhost:8080/api/admin/notifications`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** جلب إشعارات المستخدم الموجود في التوكن.
- **يستقبل:** Query اختياري `unreadOnly`، وقيمته الافتراضية `false`.
- **يرجع:** `AdminNotificationResponse[]`.

### تعديل حالة إشعار

- **Method وURL:** `PATCH http://localhost:8080/api/admin/notifications/{notificationId}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** تعليم إشعار المستخدم الحالي كمقروء أو غير مقروء. لا يمكن تعديل إشعار مستخدم آخر.
- **يستقبل:** `notificationId` وJSON مثل `{ "read": true }`.
- **يرجع:** `AdminNotificationResponse`.

إنشاء الإشعارات عملية داخلية حاليًا. `AdminNotificationResponse` يحتوي `id`, `title`,
`message`, `link`, `read`, `recipientId`, و`createdAt`.

### بيانات لوحة الإدارة

- **Method وURL:** `GET http://localhost:8080/api/admin/dashboard`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** جلب مؤشرات الطلبات والمنتجات وآخر الطلبات.
- **يستقبل:** لا شيء.
- **يرجع:** `DashboardResponse`: `newRequests`, `catalogueOrders`, `customServiceRfqs`,
  `activeProducts`, `requestsByStatus`, `recentInquiriesByType`, `recentRequests`.

---

## 11. مرفقات الطلبات

### رفع مرفق

- **Method وURL:** `POST http://localhost:8080/api/admin/attachments`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** رفع ملف وربطه بطلب موجود.
- **يستقبل:** `multipart/form-data`، الحقل `requestId` لرقم الطلب والحقل `file` للملف.
  الحد الأقصى لحجم الملف 10 MB.
- **يرجع:** `201 Created` مع `RequestAttachmentUploadResponse`.

### قائمة مرفقات طلب

- **Method وURL:** `GET http://localhost:8080/api/admin/attachments/requests/{requestId}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** عرض بيانات المرفقات المرتبطة بالطلب.
- **يستقبل:** `requestId` ضمن المسار.
- **يرجع:** `RequestAttachmentUploadResponse[]`.

### حذف مرفق

- **Method وURL:** `DELETE http://localhost:8080/api/admin/attachments/{attachmentId}`
- **الوصول:** يتطلب Bearer token.
- **الوظيفة:** حذف بيانات المرفق والملف المخزن.
- **يستقبل:** `attachmentId` ضمن المسار.
- **يرجع:** `204 No Content`.

استجابة المرفق تحتوي `id`, `originalFileName`, `mimeType`, `fileSize`, و`createdAt`.
لا توجد واجهة تنزيل للملف حاليًا.

---

## 12. الأخطاء وقيم Enums

### شكل استجابة الخطأ

```json
{
  "timestamp": "2026-12-30T18:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "path": "/api/requests",
  "fieldErrors": {
    "contactName": "must not be blank"
  }
}
```

أهم رموز HTTP:

- `400 Bad Request`: حقول ناقصة أو غير صحيحة.
- `401 Unauthorized`: التوكن مفقود أو غير صالح، أو بيانات تسجيل الدخول غير صحيحة.
- `403 Forbidden`: المستخدم مسجل الدخول لكن لا يملك الدور المطلوب.
- `404 Not Found`: السجل غير موجود أو غير منشور لمسار عام.
- `409 Conflict`: تعارض مع بيانات موجودة.
- `413 Payload Too Large`: الملف أكبر من الحد المسموح.
- `500 Internal Server Error`: خطأ غير متوقع؛ لا يعرض الرد تفاصيل داخلية.

### القيم المقبولة للـ Enums

- `AvailabilityStatus`: `AVAILABLE_TO_ORDER`, `CUSTOMIZABLE`, `MADE_TO_ORDER`,
  `UNDER_DEVELOPMENT`, `UNPUBLISHED`.
- `PricingMode`: `FIXED`, `ESTIMATED`, `REQUEST_A_QUOTE`.
- `RequestType`: `CATALOGUE_ORDER`, `CUSTOM_MANUFACTURING_RFQ`, `GENERAL_INQUIRY`,
  `EDUCATIONAL_NEED`, `PARTNERSHIP_INQUIRY`.
- `RequestStatus`: `NEW`, `UNDER_REVIEW`, `NEEDS_ADDITIONAL_INFO`, `PREPARING_QUOTE`,
  `QUOTE_SENT`, `AWAITING_CLIENT_APPROVAL`, `APPROVED`, `IN_PRODUCTION`,
  `READY_FOR_DELIVERY`, `COMPLETED`, `REJECTED`, `CANCELLED`.
- `QuotationStatus`: `DRAFT`, `SENT`, `ACCEPTED`, `REVISION_REQUESTED`, `EXPIRED`.
- `CaseStudyStatus`: `PLANNED`, `IN_PROGRESS`, `COMPLETED`, `UNDER_EVALUATION`.
- `OptionType`: `SELECT`, `TEXT`, `COLOR`, `NUMBER`, `DIMENSION`.
- `CategoryCode`: `HOME_AND_LIFESTYLE`, `GIFTS_AND_CORPORATE_PRODUCTS`,
  `EDUCATIONAL_AND_INTERACTIVE_TOOLS`, `FUNCTIONAL_AND_ENGINEERING_COMPONENTS`.
- `UserRole`: `SUPER_ADMIN`, `EDITOR`.
