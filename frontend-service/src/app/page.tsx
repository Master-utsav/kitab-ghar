"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import {
  ArrowRight,
  BookOpen,
  Feather,
  Library,
  Search,
  Sparkles,
} from "lucide-react";
import { useRouter } from "next/navigation";
import { bookApi } from "@/lib/api";
import type { BookDto } from "@/types/api";
import { BookCard } from "@/components/BookCard";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Badge } from "@/components/ui/badge";

const SHELF_CATEGORIES = [
  "Fiction",
  "Non-Fiction",
  "History",
  "Poetry",
  "Philosophy",
  "Technology",
];

export default function HomePage() {
  const router = useRouter();
  const [books, setBooks] = useState<BookDto[]>([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState("");

  useEffect(() => {
    let active = true;
    bookApi
      .list()
      .then((res) => {
        if (active) setBooks(res.data.object || []);
      })
      .catch(() => {
        if (active) setBooks([]);
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    const q = search.trim();
    router.push(q ? `/books?title=${encodeURIComponent(q)}` : "/books");
  };

  return (
    <div>
      {/* Looseleaf Editorial Hero */}
      <section className="paper-grid border-b border-border">
        <div className="mx-auto max-w-6xl px-4 py-16 sm:px-6 sm:py-24">
          <div className="grid gap-10 lg:grid-cols-12 lg:items-center">
            <div className="lg:col-span-7">
              <Badge variant="amber" className="mb-4">
                <Sparkles className="h-3 w-3" />
                Est. Kitab Ghar · Looseleaf Edition
              </Badge>
              <h1 className="font-serif text-4xl font-bold leading-[1.12] tracking-tight text-foreground sm:text-5xl lg:text-6xl">
                Every good book feels like a{" "}
                <span className="italic text-primary">saved leaf</span> from
                someone&apos;s mind.
              </h1>
              <p className="mt-5 max-w-xl text-base leading-relaxed text-muted-foreground sm:text-lg">
                Welcome to Kitab Ghar — a calm digital book house built for
                curious readers. Browse curated editions, verify your reader
                card, and place orders directly from our shelves.
              </p>

              <form
                onSubmit={handleSearch}
                className="mt-7 flex max-w-lg flex-col gap-2 sm:flex-row"
              >
                <div className="relative flex-1">
                  <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                  <Input
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                    placeholder="Search by book title..."
                    className="h-11 pl-9 bg-card"
                  />
                </div>
                <Button type="submit" size="lg" className="h-11">
                  Search Shelves
                  <ArrowRight className="h-4 w-4" />
                </Button>
              </form>

              <div className="mt-6 flex flex-wrap items-center gap-2">
                <span className="text-xs font-medium uppercase tracking-wider text-muted-foreground">
                  Popular shelves:
                </span>
                {SHELF_CATEGORIES.slice(0, 4).map((cat) => (
                  <Link
                    key={cat}
                    href={`/books?category=${encodeURIComponent(cat)}`}
                    className="rounded-sm border border-border bg-card px-2.5 py-1 text-xs text-foreground transition-colors hover:border-primary/40 hover:bg-secondary"
                  >
                    {cat}
                  </Link>
                ))}
              </div>
            </div>

            {/* Looseleaf Notebook Callout */}
            <div className="lg:col-span-5">
              <div className="paper-ruled looseleaf-margin rounded-lg border border-border p-8 pl-12 shadow-[0_12px_36px_-18px_rgba(43,33,24,0.28)]">
                <p className="font-mono text-[11px] uppercase tracking-[0.2em] text-primary">
                  Reading Room Note · No. 01
                </p>
                <blockquote className="mt-4 font-serif text-xl italic leading-8 text-foreground">
                  &ldquo;A room without books is like a body without a
                  soul.&rdquo;
                </blockquote>
                <p className="mt-2 text-sm text-muted-foreground">
                  — Marcus Tullius Cicero
                </p>

                <div className="mt-8 grid grid-cols-3 gap-4 border-t border-border pt-5">
                  <div>
                    <p className="font-serif text-2xl font-bold text-foreground">
                      {loading ? "—" : books.length}
                    </p>
                    <p className="text-xs text-muted-foreground">
                      Active Titles
                    </p>
                  </div>
                  <div>
                    <p className="font-serif text-2xl font-bold text-foreground">
                      6
                    </p>
                    <p className="text-xs text-muted-foreground">Shelves</p>
                  </div>
                  <div>
                    <p className="font-serif text-2xl font-bold text-foreground">
                      24/7
                    </p>
                    <p className="text-xs text-muted-foreground">Open Desk</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Featured Books Shelf */}
      <section className="mx-auto max-w-6xl px-4 py-14 sm:px-6">
        <div className="flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between border-b border-border pb-4">
          <div>
            <p className="text-xs font-medium uppercase tracking-[0.18em] text-primary">
              On the Front Table
            </p>
            <h2 className="mt-1 font-serif text-3xl font-bold text-foreground">
              Fresh Arrivals
            </h2>
          </div>
          <Button variant="outline" asChild>
            <Link href="/books">
              Browse Full Catalog
              <ArrowRight className="h-4 w-4" />
            </Link>
          </Button>
        </div>

        {loading ? (
          <div className="mt-8 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
            {Array.from({ length: 4 }).map((_, i) => (
              <div
                key={i}
                className="h-[360px] animate-pulse rounded-lg border border-border bg-secondary/70"
              />
            ))}
          </div>
        ) : books.length === 0 ? (
          <div className="mt-8 rounded-lg border border-dashed border-border bg-card p-12 text-center">
            <BookOpen className="mx-auto h-9 w-9 text-muted-foreground/60" />
            <h3 className="mt-3 font-serif text-lg font-semibold">
              The shelves are waiting for their first leaf
            </h3>
            <p className="mt-1 text-sm text-muted-foreground">
              Once `book-service` is running and an admin adds titles, they will
              appear here automatically.
            </p>
            <div className="mt-5 flex justify-center gap-3">
              <Button asChild>
                <Link href="/admin">Open Admin Desk</Link>
              </Button>
              <Button variant="outline" asChild>
                <Link href="/books">Go to Catalog</Link>
              </Button>
            </div>
          </div>
        ) : (
          <div className="mt-8 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
            {books.slice(0, 8).map((book) => (
              <BookCard key={book.bookId} book={book} />
            ))}
          </div>
        )}
      </section>

      {/* Three Pillars */}
      <section className="mx-auto max-w-6xl px-4 pb-8 sm:px-6">
        <div className="grid gap-5 md:grid-cols-3">
          {[
            {
              icon: Library,
              title: "Curated Catalog",
              desc: "Search by title, filter by shelf category, and track live stock before placing an order.",
            },
            {
              icon: Feather,
              title: "Reader Identity & OAuth2",
              desc: "Sign in with email/password, Google, or GitHub with JWT access & refresh token security.",
            },
            {
              icon: BookOpen,
              title: "Instant Mail Dispatches",
              desc: "Welcome letters, 6-digit OTP verification emails, and admin new-book alerts powered by mail-service.",
            },
          ].map((item) => (
            <div
              key={item.title}
              className="rounded-lg border border-border bg-card p-6"
            >
              <span className="inline-flex h-10 w-10 items-center justify-center rounded-md bg-secondary text-primary">
                <item.icon className="h-5 w-5" />
              </span>
              <h3 className="mt-4 font-serif text-lg font-semibold">
                {item.title}
              </h3>
              <p className="mt-1.5 text-sm leading-relaxed text-muted-foreground">
                {item.desc}
              </p>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
