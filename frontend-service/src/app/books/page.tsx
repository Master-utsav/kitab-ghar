"use client";

import { Suspense, useCallback, useEffect, useMemo, useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { BookOpen, RefreshCw, Search, X } from "lucide-react";
import { toast } from "sonner";
import { bookApi } from "@/lib/api";
import type { BookDto } from "@/types/api";
import { BookCard } from "@/components/BookCard";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { cn, extractErrorMessage } from "@/lib/utils";

function CatalogContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const initialTitle = searchParams.get("title") || "";
  const initialCategory = searchParams.get("category") || "";

  const [books, setBooks] = useState<BookDto[]>([]);
  const [allCategories, setAllCategories] = useState<string[]>([]);
  const [query, setQuery] = useState(initialTitle);
  const [category, setCategory] = useState(initialCategory);
  const [loading, setLoading] = useState(true);

  const loadBooks = useCallback(async (titleVal: string, catVal: string) => {
    setLoading(true);
    try {
      if (titleVal.trim()) {
        const { data } = await bookApi.search(titleVal.trim());
        setBooks(data.object || []);
      } else if (catVal.trim()) {
        const { data } = await bookApi.byCategory(catVal.trim());
        setBooks(data.object || []);
      } else {
        const { data } = await bookApi.list();
        const list = data.object || [];
        setBooks(list);
        const cats = Array.from(
          new Set(
            list
              .map((b) => b.category?.trim())
              .filter((c): c is string => Boolean(c))
          )
        ).sort();
        setAllCategories(cats);
      }
    } catch (err) {
      toast.error(extractErrorMessage(err, "Unable to load books"));
      setBooks([]);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadBooks(initialTitle, initialCategory);
  }, [initialTitle, initialCategory, loadBooks]);

  const applyFilter = (nextTitle: string, nextCategory: string) => {
    setQuery(nextTitle);
    setCategory(nextCategory);
    const params = new URLSearchParams();
    if (nextTitle.trim()) params.set("title", nextTitle.trim());
    if (nextCategory.trim()) params.set("category", nextCategory.trim());
    const qs = params.toString();
    router.replace(qs ? `/books?${qs}` : "/books");
  };

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    applyFilter(query, "");
  };

  const categoriesToShow = useMemo(() => {
    const defaults = [
      "Fiction",
      "Non-Fiction",
      "History",
      "Poetry",
      "Philosophy",
      "Technology",
    ];
    return Array.from(new Set([...allCategories, ...defaults]));
  }, [allCategories]);

  return (
    <div className="mx-auto max-w-6xl px-4 py-10 sm:px-6">
      <div className="border-b border-border pb-6">
        <p className="text-xs font-medium uppercase tracking-[0.18em] text-primary">
          Library Index
        </p>
        <div className="mt-1 flex flex-col gap-4 md:flex-row md:items-end md:justify-between">
          <div>
            <h1 className="font-serif text-3xl font-bold text-foreground sm:text-4xl">
              Book Catalog
            </h1>
            <p className="mt-1 text-sm text-muted-foreground">
              Browse all editions currently resting on the Kitab Ghar shelves.
            </p>
          </div>

          <form onSubmit={handleSearch} className="flex w-full gap-2 md:w-96">
            <div className="relative flex-1">
              <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
              <Input
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Search title..."
                className="pl-9"
              />
            </div>
            <Button type="submit">Find</Button>
            {(query || category) && (
              <Button
                type="button"
                variant="outline"
                size="icon"
                onClick={() => applyFilter("", "")}
                title="Clear filters"
              >
                <X className="h-4 w-4" />
              </Button>
            )}
          </form>
        </div>

        {/* Category Filter Chips */}
        <div className="mt-5 flex flex-wrap gap-2">
          <button
            type="button"
            onClick={() => applyFilter("", "")}
            className={cn(
              "rounded-sm border px-3 py-1 text-xs font-medium transition-colors cursor-pointer",
              !category && !initialTitle
                ? "border-primary bg-primary text-primary-foreground"
                : "border-border bg-card text-foreground hover:bg-secondary"
            )}
          >
            All Shelves
          </button>
          {categoriesToShow.map((cat) => (
            <button
              key={cat}
              type="button"
              onClick={() => applyFilter("", cat)}
              className={cn(
                "rounded-sm border px-3 py-1 text-xs font-medium transition-colors cursor-pointer",
                category.toLowerCase() === cat.toLowerCase()
                  ? "border-primary bg-primary text-primary-foreground"
                  : "border-border bg-card text-foreground hover:bg-secondary"
              )}
            >
              {cat}
            </button>
          ))}
        </div>
      </div>

      {loading ? (
        <div className="mt-8 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
          {Array.from({ length: 8 }).map((_, i) => (
            <div
              key={i}
              className="h-[360px] animate-pulse rounded-lg border border-border bg-secondary/70"
            />
          ))}
        </div>
      ) : books.length === 0 ? (
        <div className="mt-10 rounded-lg border border-dashed border-border bg-card p-14 text-center">
          <BookOpen className="mx-auto h-10 w-10 text-muted-foreground/60" />
          <h2 className="mt-3 font-serif text-xl font-semibold">
            No matching books found
          </h2>
          <p className="mt-1 text-sm text-muted-foreground">
            Try another title or clear the active shelf filter.
          </p>
          <Button
            variant="outline"
            className="mt-5"
            onClick={() => {
              applyFilter("", "");
              loadBooks("", "");
            }}
          >
            <RefreshCw className="h-4 w-4" />
            Reset Shelf View
          </Button>
        </div>
      ) : (
        <>
          <p className="mt-6 text-xs text-muted-foreground">
            Showing <span className="font-semibold text-foreground">{books.length}</span>{" "}
            {books.length === 1 ? "title" : "titles"}
            {category ? ` in “${category}”` : ""}
            {initialTitle ? ` matching “${initialTitle}”` : ""}.
          </p>
          <div className="mt-4 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
            {books.map((book) => (
              <BookCard key={book.bookId} book={book} />
            ))}
          </div>
        </>
      )}
    </div>
  );
}

export default function BooksPage() {
  return (
    <Suspense
      fallback={
        <div className="mx-auto max-w-6xl px-4 py-12 text-sm text-muted-foreground">
          Opening catalog...
        </div>
      }
    >
      <CatalogContent />
    </Suspense>
  );
}
