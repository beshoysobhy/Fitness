# FitTrack Full Stack - Spring Boot + MySQL

النسخة دي منظمة بالطريقة اللي طلبتها: كل نوع ملفات في فولدر لوحده، يعني كل Controllers في فولدر `controller`، كل Services في فولدر `service`، كل Entities في فولدر `model`، وهكذا.

## شكل المشروع داخل IntelliJ

```text
src
└── main
    ├── java
    │   └── com.shmamsa
    │       ├── config
    │       ├── controller
    │       ├── dto
    │       ├── exception
    │       ├── model
    │       ├── repository
    │       ├── security
    │       ├── service
    │       ├── util
    │       ├── validation
    │       │   └── customAnnotation
    │       └── ShmamsaApplication.java
    └── resources
        ├── application.properties
        └── static
```

---

## طريقة التشغيل

1. افتح المشروع من IntelliJ عن طريق فولدر المشروع نفسه، وليس فولدر `src`.
2. تأكد إن IntelliJ شايف ملف `pom.xml` كمشروع Maven.
3. اعمل Database في MySQL:

```sql
CREATE DATABASE IF NOT EXISTS fittrack_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

4. عدل بيانات MySQL من ملف:

```text
src/main/resources/application.properties
```

لو عندك باسورد للـ root اكتبه هنا:

```properties
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

5. شغل ملف:

```text
src/main/java/com/shmamsa/ShmamsaApplication.java
```

6. افتح الموقع:

```text
http://localhost:8080/Home.html
```

---

## بيانات الأدمن الافتراضي

أول ما المشروع يشتغل، كلاس `DataSeeder` هيعمل Admin تلقائيًا لو مش موجود:

```text
Email: admin@fittrack.com
Password: Admin@12345
```

بعد تسجيل الدخول افتح:

```text
http://localhost:8080/admin.html
```

---

# شرح الفولدرات

## 1. `com.shmamsa`

### `ShmamsaApplication.java`
ده الملف الرئيسي للمشروع.
هو نقطة تشغيل Spring Boot. لما تدوس Run عليه، Spring Boot يبدأ يشغل السيرفر الداخلي Tomcat، ويقرأ كل Controllers وServices وRepositories وConfig الموجودة تحت package `com.shmamsa`.

---

## 2. `config`
فولدر الإعدادات العامة للمشروع.

### `AppConfig.java`
فيه Beans عامة محتاجها المشروع. أهم Bean هنا هو `PasswordEncoder`.
استخدمت `BCryptPasswordEncoder` عشان الباسورد مايتخزنش في الداتابيز كنص واضح.

### `StaticPageConfig.java`
بيخلي الصفحة الرئيسية `Home.html` تفتح لما تدخل على `/` بدل ما تحتاج تكتب اسم الصفحة يدويًا.

### `DataSeeder.java`
بيتأكد عند بداية تشغيل المشروع إن فيه Admin user موجود.
لو مش موجود، بيعمله تلقائيًا بالإيميل والباسورد الافتراضيين.

---

## 3. `controller`
كل ملفات الـ Controller موجودة هنا.
الـ Controller هو الباب اللي الفرونت بيتكلم منه مع الباك.
أي URL يبدأ بـ `/api/...` بيخش غالبًا على Controller.

### `AuthController.java`
مسؤول عن:
- إنشاء حساب جديد `/api/auth/register`
- تسجيل الدخول `/api/auth/login`
- معرفة المستخدم الحالي `/api/auth/me`
- تسجيل الخروج `/api/auth/logout`

### `ProfileController.java`
مسؤول عن بيانات البروفايل مثل الطول، الوزن الحالي، الوزن المستهدف، مستوى النشاط، وهدف السعرات.

### `WeightController.java`
مسؤول عن حفظ وقراءة سجلات الوزن.
الفرونت يستخدمه عشان يرسم chart للوزن بدل التخزين في `localStorage`.

### `WorkoutController.java`
مسؤول عن progress التمارين، عدد التمارين المكتملة، والـ streak.

### `FavoriteController.java`
مسؤول عن إضافة أو حذف أو قراءة المفضلة لكل مستخدم.
يعني كل user ليه favorites خاصة بيه في MySQL.

### `PhotoController.java`
مسؤول عن صور Before و After.
الصور هنا محفوظة كـ Base64 في الداتابيز.

### `ContactController.java`
مسؤول عن Contact Us form.
أي رسالة تتبعت من الموقع تتحفظ في جدول `contact_messages`.

### `SubscriptionController.java`
مسؤول عن اختيار الباقات Packages وتسجيل اشتراك المستخدم.

### `PlanController.java`
مسؤول عن إرجاع خطط التمرين والأكل ونتائج السعرات.
ده API جاهز للفرونت بدل ما كل البيانات تكون مكتوبة Static فقط.

### `AdminController.java`
مسؤول عن صفحة الأدمن.
بيرجع summary، users، وcontact messages.
بيتحقق الأول إن المستخدم Admin.

---

## 4. `dto`
DTO معناها Data Transfer Object.
دي كائنات نقل البيانات بين الفرونت والباك.
مش لازم تكون جدول في الداتابيز.

### Auth DTOs
- `RegisterRequest.java`: شكل البيانات المطلوبة عند إنشاء حساب.
- `LoginRequest.java`: شكل بيانات تسجيل الدخول.
- `AuthResponse.java`: الرد بعد login/register، وفيه token وبيانات user.
- `UserResponse.java`: بيانات user اللي ينفع ترجع للفرونت بدون password.

### Profile DTOs
- `ProfileRequest.java`: البيانات اللي الفرونت يبعتها لتحديث البروفايل.
- `ProfileResponse.java`: البيانات اللي ترجع للفرونت.

### Weight DTOs
- `WeightEntryRequest.java`: بيانات إدخال وزن جديد.
- `WeightEntryResponse.java`: بيانات الوزن بعد الحفظ أو القراءة.

### Workout DTOs
- `WorkoutProgressResponse.java`: progress التمارين للمستخدم.

### Favorite DTOs
- `FavoriteRequest.java`: بيانات العنصر اللي المستخدم عايز يضيفه للمفضلة.
- `FavoriteResponse.java`: بيانات عنصر favorite راجع للفرونت.
- `FavoriteToggleResponse.java`: الرد بعد toggle favorite.

### Photo DTOs
- `PhotoRequest.java`: الصورة ونوعها قبل/بعد.
- `PhotoResponse.java`: الصورة الراجعة للفرونت.

### Contact DTOs
- `ContactRequest.java`: بيانات رسالة contact form.
- `ContactResponse.java`: الرسالة بعد حفظها أو عرضها للأدمن.

### Subscription DTOs
- `SubscriptionRequest.java`: بيانات الباقة المختارة.
- `SubscriptionResponse.java`: بيانات الاشتراك الراجع.

### Plan DTOs
- `PlanResponse.java`: بيانات خطة تمرين.
- `FoodResponse.java`: بيانات وجبة أو أكل.
- `CalorieResultResponse.java`: نتيجة حساب السعرات.

### Admin DTOs
- `AdminSummaryResponse.java`: أرقام ملخص لوحة الأدمن مثل عدد المستخدمين والرسائل والاشتراكات.

---

## 5. `model`
هنا كل الـ Entities والـ Enums.
الـ Entity هو كلاس بيتحول لجدول في MySQL.

### `UserAccount.java`
جدول المستخدمين.
فيه username، email، passwordHash، role، createdAt.
لا يوجد password plain text.

### `Role.java`
Enum فيه نوع المستخدم: `USER` أو `ADMIN`.

### `AuthSession.java`
جدول sessions.
بعد login بيتولد token ويتخزن هنا مع user وتاريخ انتهاء.

### `UserProfile.java`
بيانات البروفايل المرتبطة بالمستخدم.
فيه height/currentWeight/targetWeight/activityLevel/calorieGoal.

### `WeightEntry.java`
كل record وزن للمستخدم بتاريخ معين.

### `WorkoutProgress.java`
بيخزن تمارين المستخدم المكتملة والـ streak.

### `Favorite.java`
بيخزن العناصر المفضلة لكل user.

### `PhotoType.java`
Enum لنوع الصورة: `BEFORE` أو `AFTER`.

### `ProgressPhoto.java`
بيخزن صور التقدم قبل/بعد.

### `ContactMessage.java`
بيخزن رسائل صفحة Contact.

### `Subscription.java`
بيخزن الباقة المختارة من المستخدم.

---

## 6. `repository`
هنا ملفات التعامل المباشر مع الداتابيز.
كل Repository بيورث من `JpaRepository`، وده بيديك عمليات جاهزة مثل save/findAll/findById/delete/count.

الملفات الموجودة:
- `UserAccountRepository.java`
- `AuthSessionRepository.java`
- `UserProfileRepository.java`
- `WeightEntryRepository.java`
- `WorkoutProgressRepository.java`
- `FavoriteRepository.java`
- `ProgressPhotoRepository.java`
- `ContactMessageRepository.java`
- `SubscriptionRepository.java`

مثال: `UserAccountRepository` فيه دوال زي البحث بالإيميل والتأكد إن الإيميل موجود قبل التسجيل.

---

## 7. `service`
هنا منطق الشغل الأساسي Business Logic.
الـ Controller لا يكتب منطق كثير، هو يستقبل request وينادي Service.

### `AuthService.java`
مسؤول عن التسجيل، تسجيل الدخول، الخروج، التحقق من token، والتحقق من Admin.
بيستخدم `PasswordEncoder` لتشفير ومراجعة الباسورد، و`AuthTokenGenerator` لتوليد token آمن.

### `ProfileService.java`
مسؤول عن إنشاء وتحديث وإرجاع بروفايل المستخدم.

### `WeightService.java`
مسؤول عن إضافة وقراءة وحذف سجلات الوزن.

### `WorkoutService.java`
مسؤول عن تحديث progress التمارين.

### `FavoriteService.java`
مسؤول عن add/remove/toggle favorites.

### `PhotoService.java`
مسؤول عن حفظ وقراءة صور before/after.

### `ContactService.java`
مسؤول عن حفظ رسائل contact وعرضها للأدمن.

### `SubscriptionService.java`
مسؤول عن حفظ package subscription للمستخدم.

---

## 8. `security`
هنا الملفات المتعلقة بالأمان.

### `AuthTokenGenerator.java`
بيولد token عشوائي آمن باستخدام `SecureRandom` وBase64 URL-safe.
الـ token ده هو اللي الفرونت يخزنه ويبعته في كل request داخل Header:

```text
Authorization: Bearer TOKEN_HERE
```

---

## 9. `util`
هنا ملفات مساعدة عامة لا تخص Controller أو Entity معين.

### `StringNormalizer.java`
فيه دوال بسيطة لتنظيف البيانات النصية.
مثلاً:
- تحويل email إلى lowercase وإزالة المسافات.
- إزالة المسافات الزائدة من username.

---

## 10. `validation/customAnnotation`
هنا Custom Validation Annotations.

### `ValidPassword.java`
Annotation مخصصة للباسورد.
بتتكتب فوق password في `RegisterRequest`.

### `PasswordValidator.java`
ده الكلاس اللي بينفذ شروط الباسورد.
الشروط الحالية:
- من 8 إلى 80 حرف.
- يحتوي على حرف كبير.
- يحتوي على حرف صغير.
- يحتوي على رقم.

---

## 11. `resources`

### `application.properties`
ملف إعدادات المشروع.
فيه بيانات الاتصال بـ MySQL، وإعدادات JPA، وport السيرفر.

### `static`
هنا كل ملفات الفرونت:
- HTML
- CSS
- JavaScript
- الصور

Spring Boot بيقدم الملفات دي مباشرة من السيرفر.
يعني الموقع والباك شغالين من نفس المشروع وعلى نفس port.

---

# أهم APIs

```text
POST   /api/auth/register
POST   /api/auth/login
GET    /api/auth/me
POST   /api/auth/logout
GET    /api/profile
PUT    /api/profile
GET    /api/weights
POST   /api/weights
DELETE /api/weights/{id}
GET    /api/favorites
POST   /api/favorites/toggle
GET    /api/photos
POST   /api/photos
POST   /api/contact
POST   /api/subscriptions
GET    /api/admin/summary
GET    /api/admin/users
GET    /api/admin/messages
```

---

# ملاحظات مهمة

- الباسورد متشفر بـ BCrypt.
- كل بيانات المستخدم المهمة في MySQL بدل `localStorage`.
- `localStorage` أصبح فقط لتخزين token وبيانات بسيطة للواجهة.
- لو غيرت package name، لازم تعدل كل imports. النسخة دي متعدلة بالكامل على `com.shmamsa`.
- لو IntelliJ مش مظهر الفولدرات بنفس الشكل، افتح Project View واختار عرض `Project` أو فعل Compact Middle Packages.
