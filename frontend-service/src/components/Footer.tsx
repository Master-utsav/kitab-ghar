import Link from "next/link";
import { BookOpen } from "lucide-react";

export function Footer() {
  return (
    <footer className="mt-16 border-t border-border bg-[#f3ecde]">
      <div className="mx-auto max-w-6xl px-4 py-10 sm:px-6">
        <div className="flex flex-col gap-6 sm:flex-row sm:items-center sm:justify-between">
          <div className="flex items-center gap-2.5">
            <span className="flex h-8 w-8 items-center justify-center rounded-md bg-primary text-primary-foreground">
              <BookOpen className="h-4 w-4" />
            </span>
            <div>
              <p className="font-serif text-base font-semibold text-foreground">
                Kitab Ghar
              </p>
              <p className="text-xs text-muted-foreground">
                Curated shelves, printed stories, quiet mornings.
              </p>
            </div>
          </div>

          <div className="flex flex-wrap gap-x-6 gap-y-2 text-sm text-muted-foreground">
            <Link href="/" className="hover:text-foreground transition-colors">
              Reading Room
            </Link>
            <Link
              href="/books"
              className="hover:text-foreground transition-colors"
            >
              Catalog
            </Link>
            <Link
              href="/payments"
              className="hover:text-foreground transition-colors"
            >
              Orders
            </Link>
            <Link
              href="/verify-otp"
              className="hover:text-foreground transition-colors"
            >
              Verify Email
            </Link>
          </div>
        </div>
        <div className="mt-8 border-t border-border/80 pt-5 text-xs text-muted-foreground flex flex-col gap-1 sm:flex-row sm:justify-between">
          <span>&copy; {new Date().getFullYear()} Kitab Ghar — The Book House.</span>
          <span className="font-mono text-[11px]">
            Microservices Gateway · Looseleaf Edition
          </span>
        </div>
      </div>
    </footer>
  );
}
