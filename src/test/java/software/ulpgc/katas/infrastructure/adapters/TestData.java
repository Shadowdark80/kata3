package software.ulpgc.katas.infrastructure.adapters;

final class TestData {
    static final String RESPONSE = """
            {"results":[
              {"gender":"male","name":{"title":"Mr","first":"Ernesto","last":"Figueroa"},
               "email":"ernesto.figueroa@example.com","dob":{"date":"1945-10-10T05:24:07.484Z","age":81},"nat":"MX"},
              {"gender":"female","name":{"title":"Mrs","first":"Josephine","last":"Ray"},
               "email":"josephine.ray@example.com","dob":{"date":"1959-07-15T19:42:14.275Z","age":67},"nat":"US"},
              {"gender":"female","name":{"title":"Ms","first":"Lucía"},"email":"lucia@example.com","nat":"ES"}],
             "info":{"seed":"kata3","results":3,"page":1,"version":"1.4"}}""";

    static final String EXPECTED_REPORT = """
            {"totalReceived":3,"validUsers":2,"discardedUsers":1,"averageAge":74.0,
             "countByGender":{"female":1,"male":1},"countByNationality":{"MX":1,"US":1},
             "users":[{"fullName":"Ernesto Figueroa","email":"ernesto.figueroa@example.com","gender":"male","age":81,"nationality":"MX"},
                      {"fullName":"Josephine Ray","email":"josephine.ray@example.com","gender":"female","age":67,"nationality":"US"}]}""";

    private TestData() {}
}
