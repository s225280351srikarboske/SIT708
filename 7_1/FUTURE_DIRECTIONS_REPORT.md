# Future Directions Report

The Lost and Found App currently satisfies the SIT708 Pass Task 7.1 requirements by allowing users to create, store, view, filter, and remove adverts using a local Room database. In future versions, the app could be improved in several practical ways to make it more useful, reliable, and user-friendly. First, the current date field is entered manually by the user. A better version would include a DatePicker so that users can select the date more accurately and reduce typing mistakes. Input validation could also be extended by checking phone number format and limiting invalid characters.

Another important improvement would be better image handling. At the moment, the app stores the selected image URI. A future version could resize images before saving references, add image placeholders more cleanly, and support taking a photo directly with the camera as well as choosing one from storage. This would improve both usability and performance.

The search and filtering system could also be expanded. Instead of only filtering by category, users could search by item name, location, or advert type. This would make it easier to find items in larger datasets. The list interface could also be enhanced with sorting options, such as newest first or closest location.

From a software engineering perspective, the project could be improved by adding a ViewModel and LiveData to better separate UI and database logic. Unit tests and instrumented tests would also make the application more dependable. Finally, a future extension could connect the app to Firebase or a web backend so adverts can be shared between users across multiple devices instead of being stored only on one phone.
