=== DOCUMENTAȚIE LABORATOR 3 ===

1. Funcționarea Factory-ului și trecerea la Baza de Date:
   RepositoryFactory citește proprietatea 'repository.type' din config.properties.
   Pentru a trece aplicația de pe persistența în fișiere pe baza de date (Lab 4), se modifică linia din config.properties în:
   repository.type=DATABASE
   Codul din Main, Service și UI rămâne 100% neschimbat (DIP - Dependency Inversion Principle).

2. Tratarea fișierului lipsă și a liniilor corupte:
   - Fișier lipsă: În AbstractFileRepository, dacă fișierul nu există, se ignoră citirea la pornire și fișierul se creează automat la primul save.
   - Linie coruptă: Se raportează numărul liniei și mesajul de eroare în System.err și linia este ignorată, permițând aplicației să încarce restul datelor valide.

3. Principii SOLID și Șabloane de Proiectare folosite:
   - SRP (Single Responsibility Principle): Fiecare clasă are o singură responsabilitate.
   - OCP (Open-Closed Principle): Extinderea persistenței prin adăugarea subclasei fără modificarea Service-ului.
   - LSP (Liskov Substitution Principle): Subclasele FileRepository pot înlocui complet interfața Repository.
   - DIP (Dependency Inversion Principle): Service-ul și UI depind doar de interfața generică Repository.
   - Factory Pattern: Utilizat în RepositoryFactory pentru izolarea instanțierii.
   - Template Method Pattern: Utilizat în AbstractFileRepository pentru separarea algoritmului de citire de conversia specifică fiecărei entități.
   - Strategy Pattern: Utilizat în interfața Validator<T>.