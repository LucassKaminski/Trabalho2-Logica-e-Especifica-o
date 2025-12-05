#include <stdio.h>

void palindromo(int num) {
    int original = num;
    int invertido = 0;
    int dig;

    if (num < 0) {
        printf("%d não é palíndromo.\n", original);
        return;
    }

    while (num != 0) {
        dig = num % 10;
        invertido = invertido * 10 + dig;
        num /= 10;
    }

    if (original == invertido) {
        printf("%d é palíndromo.\n", original);
    } else {
        printf("%d não é palíndromo.\n", original);
    }
}

int main() {
    palindromo(121);
    palindromo(12321);
    palindromo(10);
    palindromo(-121);
    return 0;
}
