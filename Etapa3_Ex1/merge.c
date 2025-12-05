#include <stdio.h>
#include <stdlib.h>

void merge1(const int V1[], const int V2[], int V3[], int tam1, int tam2) {
    int i = 0, j = 0, k = 0;

    while (i < tam1 && j < tam2) {
        if (V1[i] <= V2[j]) {
            V3[k++] = V1[i++];
        } else {
            V3[k++] = V2[j++];
        }
    }

    while (i < tam1) {
        V3[k++] = V1[i++];
    }

    while (j < tam2) {
        V3[k++] = V2[j++];
    }
}

int main() {
    int a[] = {1, 3, 5, 7};
    int b[] = {2, 3, 6};

    int tam1 = sizeof(a)/sizeof(a[0]);
    int tam2 = sizeof(b)/sizeof(b[0]);

    int *c = malloc((tam1 + tam2) * sizeof(int));
    merge1(a, b, c, tam1, tam2);

    printf("Vetor mesclado: ");
    for (int i = 0; i < tam1 + tam2; i++) {
        printf("%d ", c[i]);
    }
    printf("\n");

    free(c);
    return 0;
}
