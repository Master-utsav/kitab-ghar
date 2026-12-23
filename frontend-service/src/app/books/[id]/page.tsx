"use client";

import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import {
  ArrowLeft,
  BookMarked,
  CheckCircle2,
  CreditCard,
  Loader2,
  Package,
} from "lucide-react";
import { toast } from "sonner";
import { bookApi, paymentApi } from "@/lib/api";
import { useAuth } from "@/context/AuthContext";
import type { BookDto, PaymentMethod } from "@/types/api";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Label } from "@/components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Separator } from "@/components/ui/separator";
import { extractErrorMessage, formatCurrency, formatDate } from "@/lib/utils";

const PAYMENT_METHODS: Array<{ value: PaymentMethod; label: string }> = [
  { value: "UPI", label: "UPI" },
  { value: "CARD", label: "Credit / Debit Card" },
  { value: "NET_BANKING", label: "Net Banking" },
  { value: "WALLET", label: "Digital Wallet" },
  { value: "COD", label: "Cash on Delivery" },
];

export default function BookDetailPage() {
  const params = useParams<{ id: string }>();
  const router = useRouter();
  const { isAuthenticated } = useAuth();

  const [book, setBook] = useState<BookDto | null>(null);
  const [loading, setLoading] = useState(true);
  const [paymentMethod, setPaymentMethod] = useState<PaymentMethod>("UPI");
  const [buying, setBuying] = useState(false);

  useEffect(() => {
    const id = Number(params.id);
    if (!Number.isFinite(id)) {
      setLoading(false);
      return;
    }
    bookApi
      .getById(id)
      .then((res) => setBook(res.data.object))
      .catch((err) => {
        toast.error(extractErrorMessage(err, "Book not found"));
        setBook(null);
      })
      .finally(() => setLoading(false));
  }, [params.id]);

  const handleBuyNow = async () => {
    if (!book) return;
    if (!isAuthenticated) {
      toast.info("Please sign in to place an order.");
      router.push("/login");
      return;
    }

    setBuying(true);
    try {
      const orderId = `ORD-${Date.now().toString(36).toUpperCase()}`;
      const { data } = await paymentApi.create({
        orderId,
        bookId: book.bookId,
        amount: book.price,
        currency: "INR",
        paymentMethod,
      });
      toast.success(
        `Order ${data.object.orderId} initiated! Ref: ${data.object.transactionReference}`
      );
      router.push("/payments");
    } catch (err) {
      toast.error(extractErrorMessage(err, "Could not initiate payment"));
    } finally {
      setBuying(false);
    }
  };

  if (loading) {
    return (
      <div className="mx-auto max-w-5xl px-4 py-14 sm:px-6">
        <div className="h-[420px] animate-pulse rounded-lg border border-border bg-secondary/70" />
      </div>
    );
  }

  if (!book) {
    return (
      <div className="mx-auto max-w-3xl px-4 py-20 text-center">
        <h1 className="font-serif text-3xl font-bold">Edition not found</h1>
        <p className="mt-2 text-muted-foreground">
          This book may have been removed from the shelves.
        </p>
        <Button className="mt-6" asChild>
          <Link href="/books">Back to Catalog</Link>
        </Button>
      </div>
    );
  }

  const inStock = book.stockQuantity > 0;

  return (
    <div className="mx-auto max-w-5xl px-4 py-10 sm:px-6">
      <Link
        href="/books"
        className="inline-flex items-center gap-1.5 text-sm text-muted-foreground hover:text-foreground transition-colors"
      >
        <ArrowLeft className="h-4 w-4" />
        Back to Catalog
      </Link>

      <div className="mt-6 grid gap-10 md:grid-cols-12">
        {/* Book Cover */}
        <div className="md:col-span-5">
          <div className="overflow-hidden rounded-lg border border-border bg-card shadow-[0_14px_38px_-18px_rgba(43,33,24,0.35)]">
            {book.coverImageUrl ? (
              // eslint-disable-next-line @next/next/no-img-element
              <img
                src={book.coverImageUrl}
                alt={book.title}
                className="aspect-[3/4] w-full object-cover"
              />
            ) : (
              <div className="book-spine flex aspect-[3/4] w-full flex-col justify-between bg-gradient-to-br from-[#8c3d2b] to-[#522115] p-8 text-[#faf6ee]">
                <div className="flex items-center justify-between text-xs uppercase tracking-[0.2em] text-[#faf6ee]/75">
                  <span>{book.category || "Edition"}</span>
                  <BookMarked className="h-4 w-4" />
                </div>
                <div>
                  <h2 className="font-serif text-3xl font-bold leading-snug">
                    {book.title}
                  </h2>
                  <p className="mt-3 text-sm text-[#faf6ee]/80">
                    {book.author}
                  </p>
                </div>
                <p className="border-t border-[#faf6ee]/25 pt-3 font-mono text-xs text-[#faf6ee]/70">
                  ISBN {book.isbn}
                </p>
              </div>
            )}
          </div>
        </div>

        {/* Details & Checkout */}
        <div className="md:col-span-7 flex flex-col">
          <div className="flex flex-wrap items-center gap-2">
            {book.category && <Badge variant="secondary">{book.category}</Badge>}
            <Badge variant={inStock ? "sage" : "destructive"}>
              <Package className="h-3 w-3" />
              {inStock ? `${book.stockQuantity} in stock` : "Out of stock"}
            </Badge>
          </div>

          <h1 className="mt-3 font-serif text-3xl font-bold leading-tight text-foreground sm:text-4xl">
            {book.title}
          </h1>
          <p className="mt-1.5 text-lg text-muted-foreground">
            by <span className="text-foreground font-medium">{book.author}</span>
          </p>

          <p className="mt-5 font-serif text-3xl font-bold text-primary">
            {formatCurrency(book.price)}
          </p>

          <Separator className="my-6" />

          <div className="paper-ruled rounded-md border border-border p-5">
            <p className="text-xs font-medium uppercase tracking-[0.16em] text-muted-foreground mb-2">
              Reader&apos;s Synopsis
            </p>
            <p className="text-sm leading-7 text-foreground/90">
              {book.description ||
                "A carefully bound edition from the Kitab Ghar shelves. No synopsis has been inscribed for this leaf yet."}
            </p>
          </div>

          <dl className="mt-6 grid grid-cols-2 gap-4 rounded-md border border-border bg-card p-4 text-sm">
            <div>
              <dt className="text-xs text-muted-foreground">ISBN</dt>
              <dd className="font-mono text-xs font-medium mt-0.5">
                {book.isbn}
              </dd>
            </div>
            <div>
              <dt className="text-xs text-muted-foreground">Added On</dt>
              <dd className="font-medium mt-0.5">
                {formatDate(book.createdAt)}
              </dd>
            </div>
          </dl>

          {/* Checkout Card */}
          <Card className="mt-6">
            <CardHeader className="pb-3">
              <CardTitle className="text-lg flex items-center gap-2">
                <CreditCard className="h-4 w-4 text-primary" />
                Order this Edition
              </CardTitle>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="space-y-2">
                <Label>Payment Method</Label>
                <Select
                  value={paymentMethod}
                  onValueChange={(v) => setPaymentMethod(v as PaymentMethod)}
                >
                  <SelectTrigger>
                    <SelectValue placeholder="Choose payment method" />
                  </SelectTrigger>
                  <SelectContent>
                    {PAYMENT_METHODS.map((pm) => (
                      <SelectItem key={pm.value} value={pm.value}>
                        {pm.label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>

              <Button
                size="lg"
                className="w-full"
                disabled={!inStock || buying}
                onClick={handleBuyNow}
              >
                {buying ? (
                  <>
                    <Loader2 className="h-4 w-4 animate-spin" />
                    Initiating Order...
                  </>
                ) : (
                  <>
                    <CheckCircle2 className="h-4 w-4" />
                    {inStock
                      ? `Place Order · ${formatCurrency(book.price)}`
                      : "Currently Out of Stock"}
                  </>
                )}
              </Button>
              {!isAuthenticated && (
                <p className="text-xs text-muted-foreground text-center">
                  You will be asked to sign in before payment is recorded.
                </p>
              )}
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  );
}
